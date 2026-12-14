package com.classroom.service;

import java.util.List;

import com.classroom.entity.Course;
import com.classroom.entity.User;

public interface CourseService {

    public Course createCourse(Course course);

    public Course updateCourse(Course course);

    public Course getCourse(Integer id);

    public Course findByClassCode(String classCode);

    public List<Course> getAllCourses();

    /**
     * Returns every class the user owns or has joined.
     */
    public List<Course> getCoursesForUser(User user);

    public boolean isOwnerOf(Course course, User user);

    public boolean canAccess(Course course, User user);

    public void leaveCourse(Integer courseId, User user);

    public void deleteCourse(Integer id);
}
