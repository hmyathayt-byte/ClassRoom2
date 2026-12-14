package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Course;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class CourseRepositoryImpl implements CourseRepository {

    private final SessionFactory sessionFactory;

    @Override
    public Course save(Course course) {
        return sessionFactory.getCurrentSession().merge(course);
    }

    @Override
    public Course findById(Integer id) {
        return sessionFactory.getCurrentSession().get(Course.class, id);
    }

    @Override
    public Course findByClassCode(String classCode) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Course c where c.classCode = :classCode", Course.class)
                .setParameter("classCode", classCode)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<Course> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from Course c order by c.id", Course.class)
                .getResultList();
    }

    @Override
    public List<Course> findByTeacherId(Integer teacherId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from Course c where c.teacherId = :teacherId order by c.id", Course.class)
                .setParameter("teacherId", teacherId)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        Course course = findById(id);
        if (course != null) {
            sessionFactory.getCurrentSession().remove(course);
        }
    }
}
