package com.classroom.repository;

import java.util.List;

import com.classroom.entity.User;

public interface UserRepository {

    public User save(User user);

    public User findById(Integer id);

    public User findByEmail(String email);

    public List<User> findAll();

    public void deleteById(Integer id);
}
