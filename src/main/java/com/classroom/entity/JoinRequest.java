package com.classroom.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * A request from a user who wants to join a class.
 * The class owner must approve the request before an enrollment is created.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "join_requests",
       uniqueConstraints = @UniqueConstraint(
               name = "uk_join_request_course_user",
               columnNames = {"course_id", "user_id"}))
public class JoinRequest {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "course_id", nullable = false)
    private Integer courseId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "requested_date", length = 255)
    private String requestedDate;

    @Column(name = "decided_date", length = 255)
    private String decidedDate;

    @Column(name = "decided_by")
    private Integer decidedBy;
}
