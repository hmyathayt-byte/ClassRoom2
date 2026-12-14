package com.classroom.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Announcement;
import com.classroom.repository.AnnouncementRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    @Override
    public Announcement createAnnouncement(Announcement announcement) {
        announcement.setPostDate(LocalDate.now().toString());
        return announcementRepository.save(announcement);
    }

    @Override
    public Announcement updateAnnouncement(Announcement announcement) {
        Announcement oldAnnouncement = announcementRepository.findById(announcement.getId());
        if (oldAnnouncement != null) {
            announcement.setPostDate(oldAnnouncement.getPostDate());
        }
        return announcementRepository.save(announcement);
    }

    @Override
    public Announcement getAnnouncement(Integer id) {
        return announcementRepository.findById(id);
    }

    @Override
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    @Override
    public List<Announcement> getAnnouncementsByCourse(Integer courseId) {
        return announcementRepository.findByCourseId(courseId);
    }

    @Override
    public void deleteAnnouncement(Integer id) {
        announcementRepository.deleteById(id);
    }
}
