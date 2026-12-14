package com.classroom.repository;

import java.util.List;

import com.classroom.entity.Submission;

public interface SubmissionRepository {

    public Submission save(Submission submission);

    public Submission findById(Integer id);

    public List<Submission> findAll();

    public List<Submission> findByAssignmentId(Integer assignmentId);

    public List<Submission> findByStudentId(Integer studentId);

    public List<Submission> findByCourseIds(List<Integer> courseIds);

    public Submission findByAssignmentAndStudent(Integer assignmentId, Integer studentId);

    public void deleteById(Integer id);

    public void deleteByAssignmentId(Integer assignmentId);

    public void deleteByAssignmentIds(List<Integer> assignmentIds);
}
