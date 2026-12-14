package com.classroom.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Course;
import com.classroom.entity.Enrollment;
import com.classroom.entity.JoinRequest;
import com.classroom.entity.User;
import com.classroom.mapper.ClassroomMapper;
import com.classroom.repository.CourseRepository;
import com.classroom.repository.EnrollmentRepository;
import com.classroom.repository.JoinRequestRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class JoinRequestServiceImpl implements JoinRequestService {

    private final JoinRequestRepository joinRequestRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ClassroomMapper classroomMapper;
    private final NotificationService notificationService;

    @Override
    public JoinRequest requestToJoin(Course course, User user) {
        if (course == null) {
            throw new IllegalArgumentException("That class code was not found.");
        }
        if (user == null) {
            throw new IllegalArgumentException("Please log in first.");
        }
        if (course.getTeacherId() != null && course.getTeacherId().equals(user.getId())) {
            throw new IllegalArgumentException("You already own this class.");
        }
        if (enrollmentRepository.findByCourseAndStudent(course.getId(), user.getId()) != null) {
            throw new IllegalArgumentException("You already joined this class.");
        }

        JoinRequest request = joinRequestRepository.findByCourseAndUser(course.getId(), user.getId());
        if (request != null && JoinRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Your join request is already waiting for the class owner to approve it.");
        }

        String today = LocalDate.now().toString();
        if (request == null) {
            request = classroomMapper.toJoinRequest(course.getId(), user.getId(), today);
        } else {
            request.setStatus(JoinRequest.STATUS_PENDING);
            request.setRequestedDate(today);
            request.setDecidedDate(null);
            request.setDecidedBy(null);
        }
        request = joinRequestRepository.save(request);

        notificationService.notifyUser(
                course.getTeacherId(),
                course.getId(),
                "JOIN_REQUEST",
                request.getId(),
                "New join request",
                user.getName() + " wants to join " + course.getTitle() + ".",
                "/course/detail/" + course.getId() + "#joinRequests");

        return request;
    }

    @Override
    public List<JoinRequest> getPendingRequests(Integer courseId) {
        if (courseId == null) {
            return List.of();
        }
        return joinRequestRepository.findPendingByCourseId(courseId);
    }

    @Override
    public int countPendingRequests(Integer courseId) {
        if (courseId == null) {
            return 0;
        }
        return joinRequestRepository.countPendingByCourseId(courseId);
    }

    @Override
    public JoinRequest approve(Integer requestId, User owner) {
        JoinRequest request = getPendingRequestForOwner(requestId, owner);
        Course course = requireCourse(request.getCourseId());

        if (enrollmentRepository.findByCourseAndStudent(request.getCourseId(), request.getUserId()) == null) {
            Enrollment enrollment = classroomMapper.toEnrollment(
                    request.getCourseId(), request.getUserId(), LocalDate.now().toString());
            enrollmentRepository.save(enrollment);
        }

        request.setStatus(JoinRequest.STATUS_APPROVED);
        request.setDecidedDate(LocalDate.now().toString());
        request.setDecidedBy(owner.getId());
        request = joinRequestRepository.save(request);

        notificationService.notifyUser(
                request.getUserId(),
                request.getCourseId(),
                "JOIN_APPROVED",
                request.getId(),
                "Join request approved",
                "Your request to join " + course.getTitle() + " was approved.",
                "/course/detail/" + course.getId());

        return request;
    }

    @Override
    public JoinRequest reject(Integer requestId, User owner) {
        JoinRequest request = getPendingRequestForOwner(requestId, owner);
        Course course = requireCourse(request.getCourseId());

        request.setStatus(JoinRequest.STATUS_REJECTED);
        request.setDecidedDate(LocalDate.now().toString());
        request.setDecidedBy(owner.getId());
        request = joinRequestRepository.save(request);

        notificationService.notifyUser(
                request.getUserId(),
                request.getCourseId(),
                "JOIN_REJECTED",
                request.getId(),
                "Join request declined",
                "Your request to join " + course.getTitle() + " was declined.",
                "/course/list");

        return request;
    }

    @Override
    public void deleteForCourse(Integer courseId) {
        if (courseId != null) {
            joinRequestRepository.deleteByCourseId(courseId);
        }
    }

    @Override
    public void deleteForUser(Integer userId) {
        if (userId == null) {
            return;
        }
        for (JoinRequest request : joinRequestRepository.findByUserId(userId)) {
            notificationService.deleteForReference("JOIN_REQUEST", request.getId());
        }
        joinRequestRepository.deleteByUserId(userId);
    }

    private JoinRequest getPendingRequestForOwner(Integer requestId, User owner) {
        if (owner == null) {
            throw new IllegalArgumentException("Please log in first.");
        }
        JoinRequest request = joinRequestRepository.findById(requestId);
        if (request == null) {
            throw new IllegalArgumentException("Join request not found.");
        }
        Course course = requireCourse(request.getCourseId());
        if (course.getTeacherId() == null || !course.getTeacherId().equals(owner.getId())) {
            throw new IllegalArgumentException("Only the class owner can review join requests.");
        }
        if (!JoinRequest.STATUS_PENDING.equals(request.getStatus())) {
            throw new IllegalArgumentException("This join request has already been handled.");
        }
        return request;
    }

    private Course requireCourse(Integer courseId) {
        Course course = courseRepository.findById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Class not found.");
        }
        return course;
    }
}
