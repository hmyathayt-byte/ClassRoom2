<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calendar - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Calendar</h1>
            <p>Assignment due dates and times from your classes.</p>
        </div>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="calendar-shell">
        <div class="calendar-toolbar">
            <h2>${monthLabel}</h2>
            <div class="calendar-controls">
                <a class="btn btn-outline btn-sm" href="${ctx}/calendar?year=${prevYear}&month=${prevMonth}">‹ Previous</a>
                <a class="btn btn-outline btn-sm" href="${ctx}/calendar">Today</a>
                <a class="btn btn-outline btn-sm" href="${ctx}/calendar?year=${nextYear}&month=${nextMonth}">Next ›</a>
            </div>
        </div>

        <div class="calendar-grid">
            <div class="calendar-weekday">Sun</div>
            <div class="calendar-weekday">Mon</div>
            <div class="calendar-weekday">Tue</div>
            <div class="calendar-weekday">Wed</div>
            <div class="calendar-weekday">Thu</div>
            <div class="calendar-weekday">Fri</div>
            <div class="calendar-weekday">Sat</div>

            <c:forEach var="day" items="${days}">
                <div class="calendar-day ${day.currentMonth ? '' : 'other-month'} ${day.today ? 'today' : ''}">
                    <span class="day-number">${day.dayNumber}</span>
                    <c:forEach var="event" items="${day.events}">
                        <a class="calendar-event" href="${ctx}/assignment/detail/${event.assignmentId}"
                           title="${event.courseTitle} — ${event.title}">
                            <time>${event.timeText}</time>
                            <span><c:out value="${event.title}" /></span>
                        </a>
                    </c:forEach>
                </div>
            </c:forEach>
        </div>
    </div>

    <p class="help-text" style="margin-top:12px;">
        Each event shows the due time and assignment title. Click an event to open the assignment.
    </p>
</div>
</body>
</html>
