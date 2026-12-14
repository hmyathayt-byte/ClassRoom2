package com.classroom.service;

import java.util.List;

import com.classroom.entity.Announcement;

public interface AnnouncementService {

    public Announcement createAnnouncement(Announcement announcement);

    public Announcement updateAnnouncement(Announcement announcement);

    public Announcement getAnnouncement(Integer id);

    public List<Announcement> getAllAnnouncements();

    public List<Announcement> getAnnouncementsByCourse(Integer courseId);

    public void deleteAnnouncement(Integer id);
}
