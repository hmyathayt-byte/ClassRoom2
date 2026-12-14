package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Assignment;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class AssignmentRepositoryImpl implements AssignmentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Assignment save(Assignment assignment) {
        return sessionFactory.getCurrentSession().merge(assignment);
    }

    @Override
    public Assignment findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Assignment.class, id);
    }

    @Override
    public List<Assignment> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Assignment a order by a.id", Assignment.class)
                .getResultList();
    }

    @Override
    public List<Assignment> findByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Assignment a where a.courseId = :courseId order by a.id", Assignment.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        Assignment assignment = findById(id);
        if (assignment != null) {
            sessionFactory.getCurrentSession().remove(assignment);
        }
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Assignment a where a.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }
}
