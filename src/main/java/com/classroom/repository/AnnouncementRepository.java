package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Announcement;

public interface AnnouncementRepository {

    public Announcement save(Announcement announcement);

    public Announcement findById(Integer id);

    public List<Announcement> findAll();

    public List<Announcement> findByCourseId(Integer courseId);

    public void deleteById(Integer id);

    public void deleteByCourseId(Integer courseId);
}
