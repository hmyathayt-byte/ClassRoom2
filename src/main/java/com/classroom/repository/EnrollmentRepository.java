package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Enrollment;

public interface EnrollmentRepository {

    public Enrollment save(Enrollment enrollment);

    public Enrollment findById(Integer id);

    public Enrollment findByCourseAndStudent(Integer courseId, Integer studentId);

    public List<Enrollment> findByCourseId(Integer courseId);

    public List<Enrollment> findByStudentId(Integer studentId);

    public void deleteById(Integer id);

    public void deleteByCourseId(Integer courseId);

    public void deleteByCourseAndStudent(Integer courseId, Integer studentId);
}
