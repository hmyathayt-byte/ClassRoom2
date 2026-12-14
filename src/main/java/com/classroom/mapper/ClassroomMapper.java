package com.classroom.mapper;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Component;

import com.classroom.dto.CalendarDay;
import com.classroom.dto.CalendarEvent;
import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.Enrollment;
import com.classroom.entity.JoinRequest;

/**
 * Converts application objects into the DTO/entity objects used by controllers
 * and services.
 */
@Component
public class ClassroomMapper {

    public CalendarEvent toCalendarEvent(Assignment assignment, Course course) {
        return new CalendarEvent(
                assignment.getId(),
                assignment.getTitle(),
                course.getTitle(),
                assignment.getDueTimeText());
    }

    public CalendarDay toCalendarDay(LocalDate date, YearMonth currentMonth, List<CalendarEvent> events) {
        return new CalendarDay(
                date,
                YearMonth.from(date).equals(currentMonth),
                date.equals(LocalDate.now()),
                events);
    }

    public Enrollment toEnrollment(Integer courseId, Integer studentId, String joinedDate) {
        return new Enrollment(null, courseId, studentId, joinedDate);
    }

    public JoinRequest toJoinRequest(Integer courseId, Integer userId, String requestedDate) {
        return new JoinRequest(
                null,
                courseId,
                userId,
                JoinRequest.STATUS_PENDING,
                requestedDate,
                null,
                null);
    }
}
