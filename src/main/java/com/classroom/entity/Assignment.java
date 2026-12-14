package com.classroom.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Work given to a class. courseId points to Course.id.
 * The due date and due time are stored separately so the teacher can pick
 * both in the assignment form.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "assignments")
public class Assignment {


    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "course_id")
    private Integer courseId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "due_date")
    private LocalDate dueDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(name = "due_time")
    private LocalTime dueTime;

    @Column(name = "max_marks")
    private Integer maxMarks;

    public String getDueDateText() {
        return dueDate == null ? "No date" : dueDate.format(DATE_FORMAT);
    }

    public String getDueTimeText() {
        return dueTime == null ? "" : dueTime.format(TIME_FORMAT);
    }

    public String getDueDateTimeText() {
        if (dueDate == null) {
            return "No due date";
        }
        if (dueTime == null) {
            return getDueDateText();
        }
        return getDueDateText() + " at " + getDueTimeText();
    }

    public boolean isOverdue() {
        if (dueDate == null) {
            return false;
        }
        LocalTime time = dueTime == null ? LocalTime.MAX : dueTime;
        return dueDate.atTime(time).isBefore(LocalDateTime.now());
    }
}
