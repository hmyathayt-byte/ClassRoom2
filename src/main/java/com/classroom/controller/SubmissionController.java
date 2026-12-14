package com.classroom.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.Submission;
import com.classroom.entity.User;
import com.classroom.service.AssignmentService;
import com.classroom.service.CourseService;
import com.classroom.service.FileStorageService;
import com.classroom.service.NotificationService;
import com.classroom.service.SubmissionService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/submission")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final AssignmentService assignmentService;
    private final CourseService courseService;
    private final UserService userService;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    @GetMapping("/list")
    public String listSubmissions(@SessionAttribute(value = "loggedUser", required = false) User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        List<Submission> submissions = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        List<Integer> ownedCourseIds = new ArrayList<>();

        for (Course course : courseService.getCoursesForUser(user)) {
            if (courseService.isOwnerOf(course, user)) {
                ownedCourseIds.add(course.getId());
            }
        }
        if (!ownedCourseIds.isEmpty()) {
            for (Submission submission : submissionService.getSubmissionsForCourses(ownedCourseIds)) {
                if (seenIds.add(submission.getId())) {
                    submissions.add(submission);
                }
            }
        }
        for (Submission submission : submissionService.getSubmissionsByStudent(user.getId())) {
            if (seenIds.add(submission.getId())) {
                submissions.add(submission);
            }
        }
        submissions.sort(Comparator.comparing(Submission::getId).reversed());

        Map<Integer, String> studentNames = new HashMap<>();
        Map<Integer, String> assignmentTitles = new HashMap<>();
        Map<Integer, String> courseTitles = new HashMap<>();

        for (Submission submission : submissions) {
            User student = userService.getUser(submission.getStudentId());
            if (student != null) {
                studentNames.put(submission.getId(), student.getName());
            }
            Assignment assignment = assignmentService.getAssignment(submission.getAssignmentId());
            if (assignment != null) {
                assignmentTitles.put(submission.getId(), assignment.getTitle());
                Course course = courseService.getCourse(assignment.getCourseId());
                if (course != null) {
                    courseTitles.put(submission.getId(), course.getTitle());
                }
            }
        }

        model.addAttribute("submissions", submissions);
        model.addAttribute("studentNames", studentNames);
        model.addAttribute("assignmentTitles", assignmentTitles);
        model.addAttribute("courseTitles", courseTitles);
        return "submissionList";
    }

    @GetMapping("/new/{assignmentId}")
    public String showSubmissionForm(@PathVariable("assignmentId") Integer assignmentId,
                                     @SessionAttribute(value = "loggedUser", required = false) User user,
                                     Model model,
                                     RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Assignment assignment = assignmentService.getAssignment(assignmentId);
        if (assignment == null) {
            return "redirect:/assignment/list";
        }

        Course course = courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.canAccess(course, user)
                || courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only class members can submit work.");
            return "redirect:/assignment/detail/" + assignmentId;
        }

        Submission submission = submissionService.getSubmissionByAssignmentAndStudent(assignmentId, user.getId());
        if (submission == null) {
            submission = new Submission();
            submission.setAssignmentId(assignmentId);
            submission.setStudentId(user.getId());
        }

        model.addAttribute("submission", submission);
        model.addAttribute("assignment", assignment);
        model.addAttribute("course", course);
        return "submissionForm";
    }

    @PostMapping("/save")
    public String saveSubmission(@SessionAttribute(value = "loggedUser", required = false) User user,
                                 @ModelAttribute Submission submission,
                                 @RequestParam(value = "file", required = false) MultipartFile file,
                                 Model model,
                                 RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Assignment assignment = assignmentService.getAssignment(submission.getAssignmentId());
        if (assignment == null) {
            return "redirect:/assignment/list";
        }

        Course course = courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.canAccess(course, user)
                || courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only class members can submit work.");
            return "redirect:/assignment/detail/" + assignment.getId();
        }

        submission.setStudentId(user.getId());
        Submission existing = submissionService.getSubmissionByAssignmentAndStudent(
                assignment.getId(), user.getId());

        String answer = submission.getAnswer() == null ? "" : submission.getAnswer().trim();
        boolean hasNewFile = file != null && !file.isEmpty();
        boolean hasExistingFile = existing != null && existing.getStoredFileName() != null;

        if (answer.isEmpty() && !hasNewFile && !hasExistingFile) {
            model.addAttribute("error", "Write an answer or upload a file.");
            model.addAttribute("submission", submission);
            model.addAttribute("assignment", assignment);
            model.addAttribute("course", course);
            return "submissionForm";
        }

        submission.setAnswer(answer);

        try {
            if (hasNewFile) {
                String originalName = fileStorageService.displayName(file);
                String storedName = fileStorageService.storeAny(file, "submissions");
                submission.setFileName(originalName);
                submission.setStoredFileName(storedName);
                submission.setFileContentType(file.getContentType());
            } else if (existing != null) {
                submission.setFileName(existing.getFileName());
                submission.setStoredFileName(existing.getStoredFileName());
                submission.setFileContentType(existing.getFileContentType());
            }
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("submission", submission);
            model.addAttribute("assignment", assignment);
            model.addAttribute("course", course);
            return "submissionForm";
        } catch (IOException e) {
            model.addAttribute("error", "The file could not be saved. Please try again.");
            model.addAttribute("submission", submission);
            model.addAttribute("assignment", assignment);
            model.addAttribute("course", course);
            return "submissionForm";
        }

        Submission saved = submissionService.submit(submission);
        if (course.getTeacherId() != null && !course.getTeacherId().equals(user.getId())) {
            notificationService.notifyUser(
                    course.getTeacherId(), course.getId(), "SUBMISSION", saved.getId(),
                    "New submission in " + course.getTitle(),
                    user.getName() + " submitted " + assignment.getTitle() + ".",
                    "/assignment/detail/" + assignment.getId());
        }
        redirect.addFlashAttribute("success", "Work submitted.");
        return "redirect:/assignment/detail/" + assignment.getId();
    }

    @PostMapping("/grade")
    public String gradeSubmission(@SessionAttribute(value = "loggedUser", required = false) User user,
                                  @RequestParam("submissionId") Integer submissionId,
                                  @RequestParam("marks") Integer marks,
                                  @RequestParam("grade") String grade,
                                  RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Submission submission = submissionService.getSubmission(submissionId);
        if (submission == null) {
            return "redirect:/submission/list";
        }

        Assignment assignment = assignmentService.getAssignment(submission.getAssignmentId());
        Course course = assignment == null ? null : courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can grade this work.");
            return "redirect:/assignment/detail/" + submission.getAssignmentId();
        }

        int maximum = assignment.getMaxMarks() == null ? 100 : assignment.getMaxMarks();
        if (marks == null || marks < 0 || marks > maximum) {
            redirect.addFlashAttribute("error", "Marks must be between 0 and " + maximum + ".");
            return "redirect:/assignment/detail/" + assignment.getId();
        }

        String cleanGrade = grade == null ? "" : grade.trim().toUpperCase();
        if (!List.of("A", "B", "C", "D").contains(cleanGrade)) {
            redirect.addFlashAttribute("error", "Grade must be A, B, C or D.");
            return "redirect:/assignment/detail/" + assignment.getId();
        }

        submissionService.grade(submissionId, marks, cleanGrade);
        notificationService.notifyUser(
                submission.getStudentId(), course.getId(), "GRADE", assignment.getId(),
                "Grade posted for " + assignment.getTitle(),
                "Marks: " + marks + " / " + maximum + ", grade: " + cleanGrade + ".",
                "/assignment/detail/" + assignment.getId());
        redirect.addFlashAttribute("success", "Marks and grade saved.");
        return "redirect:/assignment/detail/" + assignment.getId();
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable("id") Integer id,
                                                       @SessionAttribute(value = "loggedUser", required = false) User user,
                                                       HttpServletRequest request) {

        if (user == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, request.getContextPath() + "/login")
                    .build();
        }

        Submission submission = submissionService.getSubmission(id);
        if (submission == null) {
            return ResponseEntity.notFound().build();
        }

        Assignment assignment = assignmentService.getAssignment(submission.getAssignmentId());
        Course course = assignment == null ? null : courseService.getCourse(assignment.getCourseId());
        boolean isOwner = course != null && courseService.isOwnerOf(course, user);
        boolean isMine = submission.getStudentId().equals(user.getId());
        if (!isOwner && !isMine) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (submission.getStoredFileName() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Resource resource = fileStorageService.load("submissions", submission.getStoredFileName());
            ContentDisposition disposition = ContentDisposition.attachment()
                    .filename(submission.getFileName(), StandardCharsets.UTF_8)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .body(resource);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteSubmission(@PathVariable("id") Integer id,
                                   @SessionAttribute(value = "loggedUser", required = false) User user,
                                   RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Submission submission = submissionService.getSubmission(id);
        if (submission == null) {
            return "redirect:/submission/list";
        }

        Assignment assignment = assignmentService.getAssignment(submission.getAssignmentId());
        Course course = assignment == null ? null : courseService.getCourse(assignment.getCourseId());
        boolean isOwner = course != null && courseService.isOwnerOf(course, user);
        boolean isMine = submission.getStudentId().equals(user.getId());

        if (!isOwner && !isMine) {
            redirect.addFlashAttribute("error", "You cannot delete this submission.");
            return "redirect:/submission/list";
        }

        Integer assignmentId = submission.getAssignmentId();
        notificationService.deleteForReference("SUBMISSION", id);
        submissionService.deleteSubmission(id);
        redirect.addFlashAttribute("success", "Submission deleted.");
        return "redirect:/assignment/detail/" + assignmentId;
    }
}
