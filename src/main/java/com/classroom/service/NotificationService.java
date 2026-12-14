package com.classroom.service;

import java.util.List;

import com.classroom.entity.Notification;

public interface NotificationService {

    public void notifyCourseMembers(Integer courseId, Integer actorId, String type, Integer referenceId,
                                    String title, String message, String link);

    public void notifyUser(Integer userId, Integer courseId, String type, Integer referenceId,
                           String title, String message, String link);

    public List<Notification> getNotifications(Integer userId);

    public int getUnreadCount(Integer userId);

    public void markAllRead(Integer userId);

    public Notification open(Integer id, Integer userId);

    public void deleteForCourse(Integer courseId);

    public void deleteForReference(String type, Integer referenceId);

    public void deleteForUser(Integer userId);
}
