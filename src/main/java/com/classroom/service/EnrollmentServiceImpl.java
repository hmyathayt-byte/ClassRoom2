package com.classroom.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Enrollment;
import com.classroom.entity.User;
import com.classroom.repository.EnrollmentRepository;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Override
    public boolean isJoined(Integer courseId, Integer studentId) {
        if (courseId == null || studentId == null) {
            return false;
        }
        return enrollmentRepository.findByCourseAndStudent(courseId, studentId) != null;
    }

    @Override
    public List<User> getStudents(Integer courseId) {
        List<User> students = new ArrayList<>();
        for (Enrollment enrollment : enrollmentRepository.findByCourseId(courseId)) {
            User student = userRepository.findById(enrollment.getStudentId());
            if (student != null) {
                students.add(student);
            }
        }
        return students;
    }
}
