package com.classroom.controller;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.Announcement;
import com.classroom.entity.Course;
import com.classroom.entity.User;
import com.classroom.service.AnnouncementService;
import com.classroom.service.CourseService;
import com.classroom.service.NotificationService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/announcement")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final CourseService courseService;
    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/list")
    public String listAnnouncements(@SessionAttribute(value = "loggedUser", required = false) User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        List<Announcement> announcements = new ArrayList<>();
        for (Course course : courseService.getCoursesForUser(user)) {
            announcements.addAll(announcementService.getAnnouncementsByCourse(course.getId()));
        }
        announcements.sort(Comparator.comparing(Announcement::getId).reversed());

        Map<Integer, String> courseTitles = new HashMap<>();
        Map<Integer, String> authorNames = new HashMap<>();
        Map<Integer, Boolean> canManage = new HashMap<>();

        for (Announcement announcement : announcements) {
            Course course = courseService.getCourse(announcement.getCourseId());
            if (course != null) {
                courseTitles.put(announcement.getId(), course.getTitle());
                canManage.put(announcement.getId(), courseService.isOwnerOf(course, user));
            }
            User author = userService.getUser(announcement.getAuthorId());
            if (author != null) {
                authorNames.put(announcement.getId(), author.getName());
            }
        }

        model.addAttribute("announcements", announcements);
        model.addAttribute("courseTitles", courseTitles);
        model.addAttribute("authorNames", authorNames);
        model.addAttribute("canManageAnnouncements", canManage);
        return "announcementList";
    }

    @GetMapping("/new/{courseId}")
    public String showAnnouncementForm(@PathVariable("courseId") Integer courseId,
                                       @SessionAttribute(value = "loggedUser", required = false) User user,
                                       Model model,
                                       RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Course course = courseService.getCourse(courseId);
        if (course == null) {
            return "redirect:/course/list";
        }
        if (!courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can post an announcement.");
            return "redirect:/course/detail/" + courseId;
        }

        Announcement announcement = new Announcement();
        announcement.setCourseId(courseId);

        model.addAttribute("announcement", announcement);
        model.addAttribute("course", course);
        return "announcementForm";
    }

    @PostMapping("/save")
    public String saveAnnouncement(@SessionAttribute(value = "loggedUser", required = false) User user,
                                   @ModelAttribute Announcement announcement,
                                   RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        // On edit, keep the original course so a form value cannot move the post to another class.
        if (announcement.getId() != null) {
            Announcement existing = announcementService.getAnnouncement(announcement.getId());
            if (existing == null) {
                return "redirect:/announcement/list";
            }
            announcement.setCourseId(existing.getCourseId());
        }

        Course course = courseService.getCourse(announcement.getCourseId());
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can post an announcement.");
            return "redirect:/course/list";
        }
        if (announcement.getMessage() == null || announcement.getMessage().trim().isEmpty()) {
            redirect.addFlashAttribute("error", "Announcement text cannot be empty.");
            return "redirect:/course/detail/" + announcement.getCourseId();
        }

        announcement.setAuthorId(user.getId());
        announcement.setMessage(announcement.getMessage().trim());

        if (announcement.getId() == null) {
            Announcement created = announcementService.createAnnouncement(announcement);
            String preview = created.getMessage();
            if (preview != null && preview.length() > 140) {
                preview = preview.substring(0, 140) + "...";
            }
            notificationService.notifyCourseMembers(
                    course.getId(), user.getId(), "ANNOUNCEMENT", created.getId(),
                    "New announcement in " + course.getTitle(), preview,
                    "/course/detail/" + course.getId() + "#stream");
            redirect.addFlashAttribute("success", "Announcement posted.");
        } else {
            announcementService.updateAnnouncement(announcement);
            redirect.addFlashAttribute("success", "Announcement updated.");
        }

        return "redirect:/course/detail/" + announcement.getCourseId();
    }

    @GetMapping("/delete/{id}")
    public String deleteAnnouncement(@PathVariable("id") Integer id,
                                     @SessionAttribute(value = "loggedUser", required = false) User user,
                                     RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Announcement announcement = announcementService.getAnnouncement(id);
        if (announcement == null) {
            return "redirect:/course/list";
        }

        Course course = courseService.getCourse(announcement.getCourseId());
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can delete an announcement.");
            return "redirect:/course/detail/" + announcement.getCourseId();
        }

        Integer courseId = announcement.getCourseId();
        notificationService.deleteForReference("ANNOUNCEMENT", id);
        announcementService.deleteAnnouncement(id);
        redirect.addFlashAttribute("success", "Announcement deleted.");
        return "redirect:/course/detail/" + courseId;
    }
}
