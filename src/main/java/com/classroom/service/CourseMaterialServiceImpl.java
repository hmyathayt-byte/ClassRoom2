package com.classroom.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.CourseMaterial;
import com.classroom.repository.CourseMaterialRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseMaterialServiceImpl implements CourseMaterialService {

    private final CourseMaterialRepository courseMaterialRepository;

    @Override
    public CourseMaterial save(CourseMaterial material) {
        if (material.getUploadDate() == null) {
            material.setUploadDate(LocalDate.now().toString());
        }
        return courseMaterialRepository.save(material);
    }

    @Override
    public CourseMaterial getMaterial(Integer id) {
        return courseMaterialRepository.findById(id);
    }

    @Override
    public List<CourseMaterial> getMaterialsByCourse(Integer courseId) {
        return courseMaterialRepository.findByCourseId(courseId);
    }

    @Override
    public void deleteMaterial(Integer id) {
        courseMaterialRepository.deleteById(id);
    }

    @Override
    public void deleteByCourse(Integer courseId) {
        courseMaterialRepository.deleteByCourseId(courseId);
    }
}
