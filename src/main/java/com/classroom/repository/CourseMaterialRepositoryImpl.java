package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.CourseMaterial;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class CourseMaterialRepositoryImpl implements CourseMaterialRepository {

    private final SessionFactory sessionFactory;

    @Override
    public CourseMaterial save(CourseMaterial material) {
        return sessionFactory.getCurrentSession().merge(material);
    }

    @Override
    public CourseMaterial findById(Integer id) {
        return sessionFactory.getCurrentSession().get(CourseMaterial.class, id);
    }

    @Override
    public List<CourseMaterial> findByCourseId(Integer courseId) {
        return sessionFactory.getCurrentSession()
                .createQuery("from CourseMaterial m where m.courseId = :courseId order by m.id desc",
                        CourseMaterial.class)
                .setParameter("courseId", courseId)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        CourseMaterial material = findById(id);
        if (material != null) {
            sessionFactory.getCurrentSession().remove(material);
        }
    }

    @Override
    public void deleteByCourseId(Integer courseId) {
        sessionFactory.getCurrentSession()
                .createMutationQuery("delete from CourseMaterial m where m.courseId = :courseId")
                .setParameter("courseId", courseId)
                .executeUpdate();
    }
}
