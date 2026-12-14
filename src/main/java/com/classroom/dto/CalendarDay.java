package com.classroom.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One cell in the month calendar.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CalendarDay {

    private LocalDate date;
    private boolean currentMonth;
    private boolean today;
    private List<CalendarEvent> events = new ArrayList<>();

    public int getDayNumber() {
        return date == null ? 0 : date.getDayOfMonth();
    }
}
