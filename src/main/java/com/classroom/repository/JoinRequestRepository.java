package com.classroom.repository;

import java.util.List;

import com.classroom.entity.JoinRequest;

public interface JoinRequestRepository {

    public JoinRequest save(JoinRequest request);

    public JoinRequest findById(Integer id);

    public JoinRequest findByCourseAndUser(Integer courseId, Integer userId);

    public List<JoinRequest> findByCourseId(Integer courseId);

    public List<JoinRequest> findPendingByCourseId(Integer courseId);

    public List<JoinRequest> findByUserId(Integer userId);

    public int countPendingByCourseId(Integer courseId);

    public void deleteByCourseId(Integer courseId);

    public void deleteByUserId(Integer userId);
}
