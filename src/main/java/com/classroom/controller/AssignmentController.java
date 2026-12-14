package com.classroom.controller;


import java.time.LocalTime;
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

import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.Submission;
import com.classroom.entity.User;
import com.classroom.service.AssignmentService;
import com.classroom.service.CourseService;
import com.classroom.service.NotificationService;
import com.classroom.service.SubmissionService;
import com.classroom.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/assignment")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final CourseService courseService;
    private final SubmissionService submissionService;
    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/list")
    public String listAssignments(@SessionAttribute(value = "loggedUser", required = false) User user, Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        List<Assignment> assignments = new ArrayList<>();
        Map<Integer, String> courseTitles = new HashMap<>();

        for (Course course : courseService.getCoursesForUser(user)) {
            for (Assignment assignment : assignmentService.getAssignmentsByCourse(course.getId())) {
                assignments.add(assignment);
                courseTitles.put(assignment.getId(), course.getTitle());
            }
        }

        assignments.sort(Comparator
                .comparing(Assignment::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(a -> a.getDueTime() == null ? LocalTime.MAX : a.getDueTime()));

        model.addAttribute("assignments", assignments);
        model.addAttribute("courseTitles", courseTitles);
        return "assignmentList";
    }

    @GetMapping("/new/{courseId}")
    public String showAssignmentForm(@PathVariable("courseId") Integer courseId,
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
            redirect.addFlashAttribute("error", "Only the class owner can create assignments.");
            return "redirect:/course/detail/" + courseId;
        }

        Assignment assignment = new Assignment();
        assignment.setCourseId(courseId);
        assignment.setMaxMarks(100);

        model.addAttribute("assignment", assignment);
        model.addAttribute("course", course);
        return "assignmentForm";
    }

    @GetMapping("/edit/{id}")
    public String editAssignment(@PathVariable("id") Integer id,
                                 @SessionAttribute(value = "loggedUser", required = false) User user,
                                 Model model,
                                 RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Assignment assignment = assignmentService.getAssignment(id);
        if (assignment == null) {
            return "redirect:/assignment/list";
        }
        Course course = courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can edit this assignment.");
            return "redirect:/assignment/list";
        }

        model.addAttribute("assignment", assignment);
        model.addAttribute("course", course);
        return "assignmentForm";
    }

    @PostMapping("/save")
    public String saveAssignment(@SessionAttribute(value = "loggedUser", required = false) User user,
                                 @ModelAttribute Assignment assignment,
                                 Model model,
                                 RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourse(assignment.getCourseId());

        // On edit, always use the course stored in the database so the course cannot be changed by a form value.
        if (assignment.getId() != null) {
            Assignment existing = assignmentService.getAssignment(assignment.getId());
            if (existing == null) {
                return "redirect:/assignment/list";
            }
            assignment.setCourseId(existing.getCourseId());
            course = courseService.getCourse(assignment.getCourseId());
        }

        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can save assignments.");
            return "redirect:/course/list";
        }

        if (assignment.getTitle() == null || assignment.getTitle().trim().isEmpty()
                || assignment.getDueDate() == null || assignment.getDueTime() == null) {
            model.addAttribute("error", "Title, due date and due time are required.");
            model.addAttribute("assignment", assignment);
            model.addAttribute("course", course);
            return "assignmentForm";
        }

        assignment.setTitle(assignment.getTitle().trim());
        if (assignment.getMaxMarks() == null || assignment.getMaxMarks() < 1) {
            assignment.setMaxMarks(100);
        }

        if (assignment.getId() == null) {
            Assignment created = assignmentService.createAssignment(assignment);
            notificationService.notifyCourseMembers(
                    course.getId(), user.getId(), "ASSIGNMENT", created.getId(),
                    "New assignment in " + course.getTitle(),
                    created.getTitle() + " is due " + created.getDueDateTimeText() + ".",
                    "/assignment/detail/" + created.getId());
            redirect.addFlashAttribute("success", "Assignment created.");
        } else {
            assignmentService.updateAssignment(assignment);
            redirect.addFlashAttribute("success", "Assignment updated.");
        }

        return "redirect:/course/detail/" + assignment.getCourseId();
    }

    @GetMapping("/detail/{id}")
    public String assignmentDetail(@PathVariable("id") Integer id,
                                   @SessionAttribute(value = "loggedUser", required = false) User user,
                                   Model model,
                                   RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Assignment assignment = assignmentService.getAssignment(id);
        if (assignment == null) {
            redirect.addFlashAttribute("error", "Assignment not found.");
            return "redirect:/assignment/list";
        }

        Course course = courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.canAccess(course, user)) {
            redirect.addFlashAttribute("error", "You need to join this class first.");
            return "redirect:/assignment/list";
        }

        boolean isOwner = courseService.isOwnerOf(course, user);
        List<Submission> submissions = new ArrayList<>();
        Submission mySubmission = null;
        Map<Integer, String> studentNames = new HashMap<>();

        if (isOwner) {
            submissions = submissionService.getSubmissionsByAssignment(id);
            for (Submission submission : submissions) {
                User student = userService.getUser(submission.getStudentId());
                if (student != null) {
                    studentNames.put(submission.getId(), student.getName());
                }
            }
        } else {
            mySubmission = submissionService.getSubmissionByAssignmentAndStudent(id, user.getId());
        }

        model.addAttribute("assignment", assignment);
        model.addAttribute("course", course);
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("submissions", submissions);
        model.addAttribute("studentNames", studentNames);
        model.addAttribute("mySubmission", mySubmission);
        return "assignmentDetail";
    }

    @GetMapping("/delete/{id}")
    public String deleteAssignment(@PathVariable("id") Integer id,
                                   @SessionAttribute(value = "loggedUser", required = false) User user,
                                   RedirectAttributes redirect) {
        if (user == null) {
            return "redirect:/login";
        }
        Assignment assignment = assignmentService.getAssignment(id);
        if (assignment == null) {
            return "redirect:/assignment/list";
        }

        Course course = courseService.getCourse(assignment.getCourseId());
        if (course == null || !courseService.isOwnerOf(course, user)) {
            redirect.addFlashAttribute("error", "Only the class owner can delete this assignment.");
            return "redirect:/assignment/detail/" + id;
        }

        Integer courseId = assignment.getCourseId();
        for (Submission submission : submissionService.getSubmissionsByAssignment(id)) {
            notificationService.deleteForReference("SUBMISSION", submission.getId());
        }
        notificationService.deleteForReference("ASSIGNMENT", id);
        notificationService.deleteForReference("GRADE", id);
        assignmentService.deleteAssignment(id);
        redirect.addFlashAttribute("success", "Assignment deleted.");
        return "redirect:/course/detail/" + courseId;
    }
}
