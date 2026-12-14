package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.JoinRequest;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class JoinRequestRepositoryImpl implements JoinRequestRepository {

    private final SessionFactory sessionFactory;

    @Override
    public JoinRequest save(JoinRequest request) {
        return sessionFactory.getCurrentSession().merge(request);
    }

    @Override
    public JoinRequest findById(Integer id) {
        return sessionFactory.getCurrentSession().get(JoinRequest.class, id);
    }

    @Override
    public JoinRequest findByCourseAndUser(Integer courseId, Integer userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from JoinRequest r where r.courseId = :courseId and r.userId = :userId",
                        JoinRequest.class)
                .setParameter("courseId", courseId)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<JoinRequest> findByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from JoinRequest r where r.courseId = :courseId order by r.id desc",
                        JoinRequest.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public List<JoinRequest> findPendingByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from JoinRequest r where r.courseId = :courseId and r.status = :status "
                        + "order by r.id", JoinRequest.class)
                .setParameter("courseId", courseId)
                .setParameter("status", JoinRequest.STATUS_PENDING)
                .getResultList();
    }

    @Override
    public List<JoinRequest> findByUserId(Integer userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from JoinRequest r where r.userId = :userId order by r.id desc",
                        JoinRequest.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public int countPendingByCourseId(Integer courseId) {
        Long count = sessionFactory.getCurrentSession()
                .createQuery("select count(r) from JoinRequest r "
                        + "where r.courseId = :courseId and r.status = :status", Long.class)
                .setParameter("courseId", courseId)
                .setParameter("status", JoinRequest.STATUS_PENDING)
                .uniqueResult();
        return count == null ? 0 : count.intValue();
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from JoinRequest r where r.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }

    @Override
    public void deleteByUserId(Integer userId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from JoinRequest r where r.userId = :userId")
                .setParameter("userId", userId)
                .executeUpdate();
    }
}
