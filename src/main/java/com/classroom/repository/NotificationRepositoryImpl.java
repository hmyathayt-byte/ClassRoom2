package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Notification;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class NotificationRepositoryImpl implements NotificationRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Notification save(Notification notification) {
        return sessionFactory.getCurrentSession().merge(notification);
    }

    @Override
    public Notification findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Notification.class, id);
    }

    @Override
    public List<Notification> findByUserId(Integer userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Notification n where n.userId = :userId order by n.id desc",
                        Notification.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public int countUnread(Integer userId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("select count(n) from Notification n where n.userId = :userId and n.read = false",
                        Long.class)
                .setParameter("userId", userId)
                .uniqueResult();
        return count == null ? 0 : count.intValue();
    }

    @Override
    public void markAllRead(Integer userId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("update Notification n set n.read = true where n.userId = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public void markRead(Integer id, Integer userId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery(
                        "update Notification n set n.read = true where n.id = :id and n.userId = :userId")
                .setParameter("id", id)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Notification n where n.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }

    @Override
    public void deleteByTypeAndReferenceId(String type, Integer referenceId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery(
                        "delete from Notification n where n.type = :type and n.referenceId = :referenceId")
                .setParameter("type", type)
                .setParameter("referenceId", referenceId)
                .executeUpdate();
    }

    @Override
    public void deleteByUserId(Integer userId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Notification n where n.userId = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
