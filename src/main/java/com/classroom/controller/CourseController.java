package com.classroom.controller;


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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.classroom.entity.Announcement;
import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.JoinRequest;
import com.classroom.entity.User;
import com.classroom.service.AnnouncementService;
import com.classroom.service.AssignmentService;
import com.classroom.service.CourseMaterialService;
import com.classroom.service.CourseService;
import com.classroom.service.EnrollmentService;
import com.classroom.service.JoinRequestService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserService userService;
    private final AnnouncementService announcementService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final CourseMaterialService courseMaterialService;
    private final JoinRequestService joinRequestService;

    @GetMapping("/list")
    public String listCourses(@SessionAttribute(value = "loggedUser", required = false) User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }
        List<Course> courses = courseService.getCoursesForUser(user);

        Map<Integer, String> teacherNames = new HashMap<>();
        Map<Integer, Integer> studentCounts = new HashMap<>();
        Map<Integer, Integer> pendingRequestCounts = new HashMap<>();
        for (Course course : courses) {
            User teacher = userService.getUser(course.getTeacherId());
            if (teacher != null) {
                teacherNames.put(course.getId(), teacher.getName());
            }
            studentCounts.put(course.getId(), enrollmentService.getStudents(course.getId()).size());
            if (courseService.isOwnerOf(course, user)) {
                pendingRequestCounts.put(course.getId(), joinRequestService.countPendingRequests(course.getId()));
            }
        }

        model.addAttribute("courses", courses);
        model.addAttribute("teacherNames", teacherNames);
        model.addAttribute("studentCounts", studentCounts);
        model.addAttribute("pendingRequestCounts", pendingRequestCounts);
        return "courseList";
    }

    @GetMapping("/new")
    public String showCourseForm(@SessionAttribute(value = "loggedUser", required = false) User user,
                                 Model model,
                                 RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("course", new Course());
        return "courseForm";
    }

    @GetMapping("/edit/{id}")
    public String editCourse(@PathVariable("id") Integer id,
                             @SessionAttribute(value = "loggedUser", required = false) User user,
                             Model model,
                             RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Course course = courseService.getCourse(id);
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "You cannot edit this class.");
            return "redirect:/course/list";
        }
        model.addAttribute("course", course);
        return "courseForm";
    }

    @PostMapping("/save")
    public String saveCourse(@SessionAttribute(value = "loggedUser", required = false) User user,
                             @ModelAttribute Course course,
                             RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        try {
            if (course.getId() == null) {
                course.setTeacherId(user.getId());
                Course created = courseService.createCourse(course);
                redirect.addFlashAttribute("success", "Class created. Share code " + created.getClassCode() + " with your class.");
            } else {
                Course existing = courseService.getCourse(course.getId());
                if (existing == null || !courseService.isOwnerOf(existing, user)) {
                    redirect.addFlashAttribute("error", "You cannot edit this class.");
                    return "redirect:/course/list";
                }
                course.setTeacherId(user.getId());
                courseService.updateCourse(course);
                redirect.addFlashAttribute("success", "Class updated.");
            }
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/course/list";
        }

        return "redirect:/course/list";
    }

    @GetMapping("/detail/{id}")
    public String courseDetail(@PathVariable("id") Integer id,
                               @SessionAttribute(value = "loggedUser", required = false) User user,
                               Model model,
                               RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Course course = courseService.getCourse(id);
        if (course == null) {
            redirect.addFlashAttribute("error", "Class not found.");
            return "redirect:/course/list";
        }
        if (!courseService.canAccess(course, user)) {
            redirect.addFlashAttribute("error", "You need to join this class first.");
            return "redirect:/course/list";
        }

        List<Announcement> announcements = announcementService.getAnnouncementsByCourse(id);
        List<Assignment> assignments = assignmentService.getAssignmentsByCourse(id);
        Map<Integer, String> announcementAuthors = new HashMap<>();
        for (Announcement announcement : announcements) {
            User author = userService.getUser(announcement.getAuthorId());
            if (author != null) {
                announcementAuthors.put(announcement.getId(), author.getName());
            }
        }

        boolean isOwner = courseService.isOwnerOf(course, user);
        model.addAttribute("course", course);
        model.addAttribute("teacher", userService.getUser(course.getTeacherId()));
        model.addAttribute("students", enrollmentService.getStudents(id));
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("isJoined", enrollmentService.isJoined(id, user.getId()));
        model.addAttribute("announcements", announcements);
        model.addAttribute("announcementAuthors", announcementAuthors);
        model.addAttribute("assignments", assignments);
        model.addAttribute("materials", courseMaterialService.getMaterialsByCourse(id));

        if (isOwner) {
            List<JoinRequest> pendingJoinRequests = joinRequestService.getPendingRequests(id);
            Map<Integer, User> joinRequestUsers = new HashMap<>();
            for (JoinRequest request : pendingJoinRequests) {
                User requester = userService.getUser(request.getUserId());
                if (requester != null) {
                    joinRequestUsers.put(request.getUserId(), requester);
                }
            }
            model.addAttribute("pendingJoinRequests", pendingJoinRequests);
            model.addAttribute("joinRequestUsers", joinRequestUsers);
        }

        return "courseDetail";
    }

    @GetMapping("/join")
    public String showJoinForm(@SessionAttribute(value = "loggedUser", required = false) User user,
                               @RequestParam(value = "code", required = false) String code,
                               Model model,
                               RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("code", code == null ? "" : code);
        return "courseJoin";
    }

    @PostMapping("/join")
    public String joinCourse(@SessionAttribute(value = "loggedUser", required = false) User user,
                             @RequestParam("code") String code,
                             RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        try {
            Course course = courseService.findByClassCode(code);
            joinRequestService.requestToJoin(course, user);
            redirect.addFlashAttribute("success",
                    "Join request sent. The class owner must approve it before you can enter the class.");
            redirect.addFlashAttribute("code", "");
            return "redirect:/course/join";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("code", code);
            return "redirect:/course/join";
        }
    }

    @PostMapping("/requests/{id}/approve")
    public String approveJoinRequest(@PathVariable("id") Integer id,
                                     @SessionAttribute(value = "loggedUser", required = false) User user,
                                     RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        try {
            JoinRequest request = joinRequestService.approve(id, user);
            redirect.addFlashAttribute("success", "Join request approved.");
            return "redirect:/course/detail/" + request.getCourseId() + "#joinRequests";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/course/list";
        }
    }

    @PostMapping("/requests/{id}/reject")
    public String rejectJoinRequest(@PathVariable("id") Integer id,
                                    @SessionAttribute(value = "loggedUser", required = false) User user,
                                    RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        try {
            JoinRequest request = joinRequestService.reject(id, user);
            redirect.addFlashAttribute("success", "Join request declined.");
            return "redirect:/course/detail/" + request.getCourseId() + "#joinRequests";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/course/list";
        }
    }

    @GetMapping("/leave/{id}")
    public String leaveCourse(@PathVariable("id") Integer id,
                              @SessionAttribute(value = "loggedUser", required = false) User user,
                              RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        try {
            courseService.leaveCourse(id, user);
            redirect.addFlashAttribute("success", "You left the class.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/course/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteCourse(@PathVariable("id") Integer id,
                               @SessionAttribute(value = "loggedUser", required = false) User user,
                               RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Course course = courseService.getCourse(id);
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "You cannot delete this class.");
            return "redirect:/course/list";
        }
        courseService.deleteCourse(id);
        redirect.addFlashAttribute("success", "Class deleted.");
        return "redirect:/course/list";
    }
}
