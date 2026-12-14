package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Announcement;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class AnnouncementRepositoryImpl implements AnnouncementRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Announcement save(Announcement announcement) {
        return sessionFactory.getCurrentSession().merge(announcement);
    }

    @Override
    public Announcement findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Announcement.class, id);
    }

    @Override
    public List<Announcement> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Announcement a order by a.id desc", Announcement.class)
                .getResultList();
    }

    @Override
    public List<Announcement> findByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Announcement a where a.courseId = :courseId order by a.id desc", Announcement.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        Announcement announcement = findById(id);
        if (announcement != null) {
            sessionFactory.getCurrentSession().remove(announcement);
        }
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Announcement a where a.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }
}
