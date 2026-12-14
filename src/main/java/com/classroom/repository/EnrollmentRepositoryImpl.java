package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Enrollment;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class EnrollmentRepositoryImpl implements EnrollmentRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Enrollment save(Enrollment enrollment) {
        return sessionFactory.getCurrentSession().merge(enrollment);
    }

    @Override
    public Enrollment findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Enrollment.class, id);
    }

    @Override
    public Enrollment findByCourseAndStudent(Integer courseId, Integer studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Enrollment e where e.courseId = :courseId and e.studentId = :studentId",
                        Enrollment.class)
                .setParameter("courseId", courseId)
                .setParameter("studentId", studentId)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<Enrollment> findByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Enrollment e where e.courseId = :courseId order by e.id", Enrollment.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public List<Enrollment> findByStudentId(Integer studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Enrollment e where e.studentId = :studentId order by e.id", Enrollment.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        Enrollment enrollment = findById(id);
        if (enrollment != null) {
            sessionFactory.getCurrentSession().remove(enrollment);
        }
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Enrollment e where e.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }

    @Override
    public void deleteByCourseAndStudent(Integer courseId, Integer studentId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Enrollment e where e.courseId = :courseId and e.studentId = :studentId")
                .setParameter("courseId", courseId)
                .setParameter("studentId", studentId)
                .executeUpdate();
    }
}
