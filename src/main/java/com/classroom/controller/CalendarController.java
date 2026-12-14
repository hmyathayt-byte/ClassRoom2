package com.classroom.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.classroom.dto.CalendarDay;
import com.classroom.dto.CalendarEvent;
import com.classroom.entity.Assignment;
import com.classroom.entity.Course;
import com.classroom.entity.User;
import com.classroom.mapper.ClassroomMapper;
import com.classroom.service.AssignmentService;
import com.classroom.service.CourseService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/calendar")
@RequiredArgsConstructor
public class CalendarController {

    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final ClassroomMapper classroomMapper;

    @GetMapping
    public String calendar(@SessionAttribute(value = "loggedUser", required = false) User user,
                           @RequestParam(value = "year", required = false) Integer year,
                           @RequestParam(value = "month", required = false) Integer month,
                           Model model) {
        if (user == null) {
            return "redirect:/login";
        }

        YearMonth current;
        try {
            current = (year == null || month == null) ? YearMonth.now() : YearMonth.of(year, month);
        } catch (Exception e) {
            current = YearMonth.now();
        }

        Map<LocalDate, List<CalendarEvent>> eventsByDate = new HashMap<>();

        for (Course course : courseService.getCoursesForUser(user)) {
            for (Assignment assignment : assignmentService.getAssignmentsByCourse(course.getId())) {
                if (assignment.getDueDate() == null) {
                    continue;
                }
                CalendarEvent event = classroomMapper.toCalendarEvent(assignment, course);
                eventsByDate.computeIfAbsent(assignment.getDueDate(), key -> new ArrayList<>()).add(event);
            }
        }

        LocalDate firstOfMonth = current.atDay(1);
        int leadingDays = firstOfMonth.getDayOfWeek().getValue() % 7; // Sunday = 0
        LocalDate start = firstOfMonth.minusDays(leadingDays);

        List<CalendarDay> days = new ArrayList<>();
        for (int i = 0; i < 42; i++) {
            LocalDate date = start.plusDays(i);
            CalendarDay day = classroomMapper.toCalendarDay(
                    date, current, eventsByDate.getOrDefault(date, List.of()));
            days.add(day);
        }

        YearMonth previous = current.minusMonths(1);
        YearMonth next = current.plusMonths(1);

        model.addAttribute("monthLabel",
                current.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + current.getYear());
        model.addAttribute("prevYear", previous.getYear());
        model.addAttribute("prevMonth", previous.getMonthValue());
        model.addAttribute("nextYear", next.getYear());
        model.addAttribute("nextMonth", next.getMonthValue());
        model.addAttribute("days", days);
        return "calendar";
    }
}
