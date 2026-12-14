package com.classroom.service;

import java.util.List;

import com.classroom.entity.Course;
import com.classroom.entity.JoinRequest;
import com.classroom.entity.User;

public interface JoinRequestService {

    public JoinRequest requestToJoin(Course course, User user);

    public List<JoinRequest> getPendingRequests(Integer courseId);

    public int countPendingRequests(Integer courseId);

    public JoinRequest approve(Integer requestId, User owner);

    public JoinRequest reject(Integer requestId, User owner);

    public void deleteForCourse(Integer courseId);

    public void deleteForUser(Integer userId);
}
