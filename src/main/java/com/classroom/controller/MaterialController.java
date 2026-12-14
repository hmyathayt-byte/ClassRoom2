package com.classroom.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.Course;
import com.classroom.entity.CourseMaterial;
import com.classroom.entity.User;
import com.classroom.service.CourseMaterialService;
import com.classroom.service.CourseService;
import com.classroom.service.FileStorageService;
import com.classroom.service.NotificationService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/material")
@RequiredArgsConstructor
public class MaterialController {

    private final CourseService courseService;
    private final CourseMaterialService courseMaterialService;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    @PostMapping("/upload")
    public String uploadMaterial(@SessionAttribute(value = "loggedUser", required = false) User user,
                                 @RequestParam("courseId") Integer courseId,
                                 @RequestParam(value = "title", required = false) String title,
                                 @RequestParam(value = "file", required = false) MultipartFile file,
                                 RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourse(courseId);
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can upload files.");
            return "redirect:/course/list";
        }

        try {
            String originalName = fileStorageService.displayName(file);
            String storedName = fileStorageService.store(
                    file, "materials", FileStorageService.ZIP_EXTENSIONS);

            CourseMaterial material = new CourseMaterial();
            material.setCourseId(courseId);
            material.setTitle(title == null || title.trim().isEmpty() ? originalName : title.trim());
            material.setOriginalFileName(originalName);
            material.setStoredFileName(storedName);
            material.setContentType(file.getContentType());
            material.setUploadedBy(user.getId());
            CourseMaterial saved = courseMaterialService.save(material);
            notificationService.notifyCourseMembers(
                    course.getId(), user.getId(), "MATERIAL", saved.getId(),
                    "New file in " + course.getTitle(),
                    saved.getTitle() + " was added to the class files.",
                    "/course/detail/" + course.getId() + "#files");

            redirect.addFlashAttribute("success", "ZIP file uploaded.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (IOException e) {
            redirect.addFlashAttribute("error", "The file could not be saved. Please try again.");
        }
        return "redirect:/course/detail/" + courseId;
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable("id") Integer id,
                                                     @SessionAttribute(value = "loggedUser", required = false) User user,
                                                     HttpServletRequest request) {

        if (user == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, request.getContextPath() + "/login")
                    .build();
        }

        CourseMaterial material = courseMaterialService.getMaterial(id);
        if (material == null) {
            return ResponseEntity.notFound().build();
        }

        Course course = courseService.getCourse(material.getCourseId());
        if (course == null || !courseService.canAccess(course, user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            Resource resource = fileStorageService.load("materials", material.getStoredFileName());
            ContentDisposition disposition = ContentDisposition.attachment()
                    .filename(material.getOriginalFileName(), StandardCharsets.UTF_8)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .body(resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
