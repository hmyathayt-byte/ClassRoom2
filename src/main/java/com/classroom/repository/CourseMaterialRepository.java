package com.classroom.repository;

import java.util.List;

import com.classroom.entity.CourseMaterial;

public interface CourseMaterialRepository {

    public CourseMaterial save(CourseMaterial material);

    public CourseMaterial findById(Integer id);

    public List<CourseMaterial> findByCourseId(Integer courseId);

    public void deleteById(Integer id);

    public void deleteByCourseId(Integer courseId);
}
