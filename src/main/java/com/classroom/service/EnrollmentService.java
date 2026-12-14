package com.classroom.service;

import java.util.List;

import com.classroom.entity.User;

public interface EnrollmentService {

    public boolean isJoined(Integer courseId, Integer studentId);

    public List<User> getStudents(Integer courseId);
}
