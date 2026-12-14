package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Assignment;

public interface AssignmentRepository {

    public Assignment save(Assignment assignment);

    public Assignment findById(Integer id);

    public List<Assignment> findAll();

    public List<Assignment> findByCourseId(Integer courseId);

    public void deleteById(Integer id);

    public void deleteByCourseId(Integer courseId);
}
