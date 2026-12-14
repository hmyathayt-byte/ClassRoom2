package com.classroom.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.classroom.entity.Announcement;
import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.User;
import com.classroom.service.AnnouncementService;
import com.classroom.service.AssignmentService;
import com.classroom.service.CourseService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CourseService courseService;
    private final AnnouncementService announcementService;
    private final AssignmentService assignmentService;
    private final UserService userService;

    @GetMapping("/")
    public String home(@SessionAttribute(value = "loggedUser", required = false) User user, Model model) {

        List<Course> myCourses = courseService.getCoursesForUser(user);
        List<Announcement> announcements = new ArrayList<>();
        List<Assignment> upcoming = new ArrayList<>();
        Map<Integer, String> teacherNames = new HashMap<>();
        Map<Integer, String> courseTitles = new HashMap<>();
        Map<Integer, String> authorNames = new HashMap<>();
        Map<Integer, String> upcomingCourseTitles = new HashMap<>();

        for (Course course : myCourses) {
            courseTitles.put(course.getId(), course.getTitle());
            User teacher = userService.getUser(course.getTeacherId());
            if (teacher != null) {
                teacherNames.put(course.getId(), teacher.getName());
            }

            announcements.addAll(announcementService.getAnnouncementsByCourse(course.getId()));

            for (Assignment assignment : assignmentService.getAssignmentsByCourse(course.getId())) {
                if (assignment.getDueDate() != null && !assignment.getDueDate().isBefore(LocalDate.now())) {
                    upcoming.add(assignment);
                    upcomingCourseTitles.put(assignment.getId(), course.getTitle());
                }
            }
        }

        announcements.sort(Comparator.comparing(Announcement::getId).reversed());
        upcoming.sort(Comparator.comparing(Assignment::getDueDate)
                .thenComparing(a -> a.getDueTime() == null ? LocalTime.MAX : a.getDueTime()));

        for (Announcement announcement : announcements) {
            User author = userService.getUser(announcement.getAuthorId());
            if (author != null) {
                authorNames.put(announcement.getId(), author.getName());
            }
        }

        model.addAttribute("myCourses", myCourses);
        model.addAttribute("teacherNames", teacherNames);
        model.addAttribute("courseTitles", courseTitles);
        model.addAttribute("announcements", announcements.size() > 4 ? announcements.subList(0, 4) : announcements);
        model.addAttribute("authorNames", authorNames);
        model.addAttribute("upcoming", upcoming.size() > 5 ? upcoming.subList(0, 5) : upcoming);
        model.addAttribute("upcomingCourseTitles", upcomingCourseTitles);
        model.addAttribute("todayText", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d")));
        return "home";
    }
}
