package com.classroom.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Assignment;
import com.classroom.repository.AssignmentRepository;
import com.classroom.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    public Assignment createAssignment(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    @Override
    public Assignment updateAssignment(Assignment assignment) {
        return assignmentRepository.save(assignment);
    }

    @Override
    public Assignment getAssignment(Integer id) {
        return assignmentRepository.findById(id);
    }

    @Override
    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    @Override
    public List<Assignment> getAssignmentsByCourse(Integer courseId) {
        return assignmentRepository.findByCourseId(courseId);
    }

    /**
     * Removes the assignment and all answers submitted for it.
     */
    @Override
    public void deleteAssignment(Integer id) {
        submissionRepository.deleteByAssignmentId(id);
        assignmentRepository.deleteById(id);
    }
}
