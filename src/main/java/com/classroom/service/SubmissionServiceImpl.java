package com.classroom.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.Submission;
import com.classroom.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;

    @Override
    public Submission submit(Submission submission) {

        // If the student already submitted, update the old answer instead of adding a duplicate.
        Submission existing = submissionRepository.findByAssignmentAndStudent(
                submission.getAssignmentId(), submission.getStudentId());

        if (existing != null) {
            existing.setAnswer(submission.getAnswer());
            existing.setFileName(submission.getFileName());
            existing.setStoredFileName(submission.getStoredFileName());
            existing.setFileContentType(submission.getFileContentType());
            existing.setSubmittedDate(LocalDate.now().toString());
            existing.setStatus("SUBMITTED");
            existing.setMarks(null);
            existing.setGrade(null);
            return submissionRepository.save(existing);
        }

        submission.setSubmittedDate(LocalDate.now().toString());
        submission.setStatus("SUBMITTED");
        submission.setMarks(null);
        submission.setGrade(null);
        return submissionRepository.save(submission);
    }

    @Override
    public Submission grade(Integer submissionId, Integer marks, String grade) {
        Submission submission = submissionRepository.findById(submissionId);
        if (submission != null) {
            submission.setMarks(marks);
            submission.setGrade(grade);
            submission.setStatus("GRADED");
            return submissionRepository.save(submission);
        }
        return null;
    }

    @Override
    public Submission getSubmission(Integer id) {
        return submissionRepository.findById(id);
    }

    @Override
    public Submission getSubmissionByAssignmentAndStudent(Integer assignmentId, Integer studentId) {
        return submissionRepository.findByAssignmentAndStudent(assignmentId, studentId);
    }

    @Override
    public List<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    @Override
    public List<Submission> getSubmissionsByAssignment(Integer assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }

    @Override
    public List<Submission> getSubmissionsByStudent(Integer studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    @Override
    public List<Submission> getSubmissionsForCourses(List<Integer> courseIds) {
        return submissionRepository.findByCourseIds(courseIds);
    }

    @Override
    public void deleteSubmission(Integer id) {
        submissionRepository.deleteById(id);
    }
}
