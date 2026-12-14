package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Notification;

public interface NotificationRepository {

    public Notification save(Notification notification);

    public Notification findById(Integer id);

    public List<Notification> findByUserId(Integer userId);

    public int countUnread(Integer userId);

    public void markAllRead(Integer userId);

    public void markRead(Integer id, Integer userId);

    public void deleteByCourseId(Integer courseId);

    public void deleteByTypeAndReferenceId(String type, Integer referenceId);

    public void deleteByUserId(Integer userId);
}
