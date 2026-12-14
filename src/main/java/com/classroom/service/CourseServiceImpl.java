package com.classroom.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.Enrollment;
import com.classroom.entity.User;
import com.classroom.repository.AnnouncementRepository;
import com.classroom.repository.AssignmentRepository;
import com.classroom.repository.CourseMaterialRepository;
import com.classroom.repository.CourseRepository;
import com.classroom.repository.EnrollmentRepository;
import com.classroom.repository.JoinRequestRepository;
import com.classroom.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private static final String CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CourseRepository courseRepository;
    private final AnnouncementRepository announcementRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseMaterialRepository courseMaterialRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final NotificationService notificationService;

    @Override
    public Course createCourse(Course course) {
        if (course == null || course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        course.setTitle(course.getTitle().trim());
        course.setCreatedDate(LocalDate.now().toString());
        course.setClassCode(generateUniqueClassCode());
        return courseRepository.save(course);
    }

    @Override
    public Course updateCourse(Course course) {
        Course oldCourse = courseRepository.findById(course.getId());
        if (oldCourse == null) {
            throw new IllegalArgumentException("Class not found.");
        }
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Class name is required.");
        }
        course.setTitle(course.getTitle().trim());
        course.setCreatedDate(oldCourse.getCreatedDate());
        course.setClassCode(oldCourse.getClassCode());
        course.setTeacherId(oldCourse.getTeacherId());
        return courseRepository.save(course);
    }

    @Override
    public Course getCourse(Integer id) {
        return ensureClassCode(courseRepository.findById(id));
    }

    @Override
    public Course findByClassCode(String classCode) {
        if (classCode == null || classCode.trim().isEmpty()) {
            return null;
        }
        return courseRepository.findByClassCode(classCode.trim().toUpperCase());
    }

    @Override
    public List<Course> getAllCourses() {
        List<Course> courses = courseRepository.findAll();
        for (Course course : courses) {
            ensureClassCode(course);
        }
        return courses;
    }

    @Override
    public List<Course> getCoursesForUser(User user) {
        if (user == null) {
            return List.of();
        }

        List<Course> courses = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();

        for (Course course : courseRepository.findByTeacherId(user.getId())) {
            Course ready = ensureClassCode(course);
            if (ready != null && addedIds.add(ready.getId())) {
                courses.add(ready);
            }
        }
        for (Enrollment enrollment : enrollmentRepository.findByStudentId(user.getId())) {
            Course course = ensureClassCode(courseRepository.findById(enrollment.getCourseId()));
            if (course != null && addedIds.add(course.getId())) {
                courses.add(course);
            }
        }
        return courses;
    }

    @Override
    public boolean isOwnerOf(Course course, User user) {
        return course != null
                && user != null
                && course.getTeacherId() != null
                && course.getTeacherId().equals(user.getId());
    }

    @Override
    public boolean canAccess(Course course, User user) {
        if (course == null || user == null) {
            return false;
        }
        if (isOwnerOf(course, user)) {
            return true;
        }
        return enrollmentRepository.findByCourseAndStudent(course.getId(), user.getId()) != null;
    }

    @Override
    public void leaveCourse(Integer courseId, User user) {
        if (user == null || courseId == null) {
            return;
        }
        Course course = courseRepository.findById(courseId);
        if (isOwnerOf(course, user)) {
            throw new IllegalArgumentException("Class owners cannot leave their own class.");
        }
        enrollmentRepository.deleteByCourseAndStudent(courseId, user.getId());
    }

    /**
     * Removes the course and everything that belongs to it:
     * submissions, assignments, announcements and student enrollments.
     */
    @Override
    public void deleteCourse(Integer id) {
        List<Assignment> assignments = assignmentRepository.findByCourseId(id);
        List<Integer> assignmentIds = new ArrayList<>();
        for (Assignment assignment : assignments) {
            assignmentIds.add(assignment.getId());
        }
        submissionRepository.deleteByAssignmentIds(assignmentIds);
        assignmentRepository.deleteByCourseId(id);
        announcementRepository.deleteByCourseId(id);
        enrollmentRepository.deleteByCourseId(id);
        joinRequestRepository.deleteByCourseId(id);
        courseMaterialRepository.deleteByCourseId(id);
        notificationService.deleteForCourse(id);
        courseRepository.deleteById(id);
    }

    /**
     * Older classes may have been created before class codes existed.
     * Give them a code the first time they are read.
     */
    private Course ensureClassCode(Course course) {
        if (course == null) {
            return null;
        }
        if (course.getClassCode() == null || course.getClassCode().trim().isEmpty()) {
            course.setClassCode(generateUniqueClassCode());
            return courseRepository.save(course);
        }
        return course;
    }

    private String generateUniqueClassCode() {
        for (int attempt = 0; attempt < 100; attempt++) {
            StringBuilder code = new StringBuilder(7);
            for (int i = 0; i < 7; i++) {
                code.append(CODE_CHARACTERS.charAt(RANDOM.nextInt(CODE_CHARACTERS.length())));
            }
            String value = code.toString();
            if (courseRepository.findByClassCode(value) == null) {
                return value;
            }
        }
        throw new IllegalStateException("Could not generate a unique class code.");
    }
}
