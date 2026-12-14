package com.classroom.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One assignment shown inside a calendar day.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CalendarEvent {

    private Integer assignmentId;
    private String title;
    private String courseTitle;
    private String timeText;
}
