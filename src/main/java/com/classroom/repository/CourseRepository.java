package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Course;

public interface CourseRepository {

    public Course save(Course course);

    public Course findById(Integer id);

    public Course findByClassCode(String classCode);

    public List<Course> findAll();

    public List<Course> findByTeacherId(Integer teacherId);

    public void deleteById(Integer id);
}
