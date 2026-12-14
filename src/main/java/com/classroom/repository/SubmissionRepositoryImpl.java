package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Submission;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class SubmissionRepositoryImpl implements SubmissionRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Submission save(Submission submission) {
        return sessionFactory.getCurrentSession().merge(submission);
    }

    @Override
    public Submission findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Submission.class, id);
    }

    @Override
    public List<Submission> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Submission s order by s.id desc", Submission.class)
                .getResultList();
    }

    @Override
    public List<Submission> findByAssignmentId(Integer assignmentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Submission s where s.assignmentId = :assignmentId order by s.id", Submission.class)
                .setParameter("assignmentId", assignmentId)
                .getResultList();
    }

    @Override
    public List<Submission> findByStudentId(Integer studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Submission s where s.studentId = :studentId order by s.id desc", Submission.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    @Override
    public List<Submission> findByCourseIds(List<Integer> courseIds) {
        if (courseIds == null || courseIds.isEmpty()) {
            return List.of();
        }
        return sessionFactory.getCurrentSession()
                .createQuery("select s from Submission s, Assignment a "
                        + "where s.assignmentId = a.id and a.courseId in :courseIds order by s.id desc",
                        Submission.class)
                .setParameter("courseIds", courseIds)
                .getResultList();
    }

    @Override
    public Submission findByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Submission s where s.assignmentId = :assignmentId and s.studentId = :studentId",
                        Submission.class)
                .setParameter("assignmentId", assignmentId)
                .setParameter("studentId", studentId)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public void deleteById(Integer id) {
        Submission submission = findById(id);
        if (submission != null) {
            sessionFactory.getCurrentSession().remove(submission);
        }
    }

    @Override
    public void deleteByAssignmentId(Integer assignmentId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Submission s where s.assignmentId = :assignmentId")
                .setParameter("assignmentId", assignmentId)
                .executeUpdate();
    }

    @Override
    public void deleteByAssignmentIds(List<Integer> assignmentIds) {
        if (assignmentIds == null || assignmentIds.isEmpty()) {
            return;
        }
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from Submission s where s.assignmentId in :ids")
                .setParameter("ids", assignmentIds)
                .executeUpdate();
    }
}
