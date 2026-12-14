package com.classroom.service;

import java.util.List;

import com.classroom.entity.Submission;

public interface SubmissionService {

    public Submission submit(Submission submission);

    public Submission grade(Integer submissionId, Integer marks, String grade);

    public Submission getSubmission(Integer id);

    public Submission getSubmissionByAssignmentAndStudent(Integer assignmentId, Integer studentId);

    public List<Submission> getAllSubmissions();

    public List<Submission> getSubmissionsByAssignment(Integer assignmentId);

    public List<Submission> getSubmissionsByStudent(Integer studentId);

    public List<Submission> getSubmissionsForCourses(List<Integer> courseIds);

    public void deleteSubmission(Integer id);
}
