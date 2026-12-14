package com.classroom.repository;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.User;

import lombok.RequiredArgsConstructor;

@Repository
@Transactional
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final SessionFactory sessionFactory;

    @Override
    public User save(User user) {
        return sessionFactory.getCurrentSession().merge(user);
    }

    @Override
    public User findById(Integer id) {
        return sessionFactory.getCurrentSession().get(User.class, id);
    }

    @Override
    public User findByEmail(String email) {
        return sessionFactory.getCurrentSession()
                .createQuery("from User u where u.email = :email", User.class)
                .setParameter("email", email)
                .setMaxResults(1)
                .uniqueResult();
    }

    @Override
    public List<User> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("from User u order by u.id", User.class)
                .getResultList();
    }

    @Override
    public void deleteById(Integer id) {
        User user = findById(id);
        if (user != null) {
            sessionFactory.getCurrentSession().remove(user);
        }
    }
}
