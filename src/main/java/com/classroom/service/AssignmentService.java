package com.classroom.service;

import java.util.List;

import com.classroom.entity.Assignment;

public interface AssignmentService {

    public Assignment createAssignment(Assignment assignment);

    public Assignment updateAssignment(Assignment assignment);

    public Assignment getAssignment(Integer id);

    public List<Assignment> getAllAssignments();

    public List<Assignment> getAssignmentsByCourse(Integer courseId);

    public void deleteAssignment(Integer id);
}
