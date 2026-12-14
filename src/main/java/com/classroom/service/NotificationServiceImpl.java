package com.classroom.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Enrollment;
import com.classroom.entity.Notification;
import com.classroom.repository.EnrollmentRepository;
import com.classroom.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final NotificationRepository notificationRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public void notifyCourseMembers(Integer courseId, Integer actorId, String type, Integer referenceId,
                                    String title, String message, String link) {
        if (courseId == null) {
            return;
        }

        Set<Integer> userIds = new HashSet<>();
        for (Enrollment enrollment : enrollmentRepository.findByCourseId(courseId)) {
            Integer userId = enrollment.getStudentId();
            if (userId != null && !userId.equals(actorId)) {
                userIds.add(userId);
            }
        }
        for (Integer userId : userIds) {
            notifyUser(userId, courseId, type, referenceId, title, message, link);
        }
    }

    @Override
    public void notifyUser(Integer userId, Integer courseId, String type, Integer referenceId,
                           String title, String message, String link) {
        if (userId == null) {
            return;
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setCourseId(courseId);
        notification.setType(trim(type, 40));
        notification.setReferenceId(referenceId);
        notification.setTitle(trim(title, 255));
        notification.setMessage(trim(message, 1000));
        notification.setLink(trim(link, 500));
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now().format(DATE_FORMAT));
        notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getNotifications(Integer userId) {
        if (userId == null) {
            return List.of();
        }
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public int getUnreadCount(Integer userId) {
        if (userId == null) {
            return 0;
        }
        return notificationRepository.countUnread(userId);
    }

    @Override
    public void markAllRead(Integer userId) {
        if (userId != null) {
            notificationRepository.markAllRead(userId);
        }
    }

    @Override
    public Notification open(Integer id, Integer userId) {
        if (id == null || userId == null) {
            return null;
        }
        Notification notification = notificationRepository.findById(id);
        if (notification == null || !userId.equals(notification.getUserId())) {
            return null;
        }
        if (!notification.isRead()) {
            notificationRepository.markRead(id, userId);
            notification.setRead(true);
        }
        return notification;
    }

    @Override
    public void deleteForCourse(Integer courseId) {
        if (courseId != null) {
            notificationRepository.deleteByCourseId(courseId);
        }
    }

    @Override
    public void deleteForReference(String type, Integer referenceId) {
        if (type != null && referenceId != null) {
            notificationRepository.deleteByTypeAndReferenceId(type, referenceId);
        }
    }

    @Override
    public void deleteForUser(Integer userId) {
        if (userId != null) {
            notificationRepository.deleteByUserId(userId);
        }
    }

    private String trim(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String clean = value.trim();
        return clean.length() <= maxLength ? clean : clean.substring(0, maxLength);
    }
}
