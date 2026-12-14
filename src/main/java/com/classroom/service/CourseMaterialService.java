package com.classroom.service;

import java.util.List;

import com.classroom.entity.CourseMaterial;

public interface CourseMaterialService {

    public CourseMaterial save(CourseMaterial material);

    public CourseMaterial getMaterial(Integer id);

    public List<CourseMaterial> getMaterialsByCourse(Integer courseId);

    public void deleteMaterial(Integer id);

    public void deleteByCourse(Integer courseId);
}
