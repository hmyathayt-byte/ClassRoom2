package com.classroom.service;

import java.util.List;

import com.classroom.entity.User;

public interface UserService {

    public User register(User user);

    public User login(String email, String password);

    public User getUser(Integer id);

    public User getUserByEmail(String email);

    public List<User> getAllUsers();

    public boolean isValidEmail(String email);

    public User updateProfile(Integer userId, String name);

    public User updateRecoveryEmail(Integer userId, String currentPassword, String recoveryEmail);

    public void changePassword(Integer userId, String currentPassword, String newPassword);

    public void resetPassword(Integer userId, String newPassword);

    public void deleteUser(Integer id);
}
