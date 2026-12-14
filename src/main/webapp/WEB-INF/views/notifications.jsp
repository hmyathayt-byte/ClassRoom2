<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Notifications - Classroom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Notifications</h1>
            <p>Announcements, assignments, grades and join requests from your classes.</p>
        </div>
        <c:if test="${unreadNotificationCount > 0}">
            <form method="post" action="${ctx}/notifications/read-all">
                <button class="btn btn-outline" type="submit">Mark all as read</button>
            </form>
        </c:if>
    </div>

    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty notifications}">
            <div class="empty-state">
                <h3>You are all caught up</h3>
                <p>When something new is posted in one of your classes, it will appear here.</p>
                <a class="btn btn-primary" href="${ctx}/course/list">Go to classes</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="notification-list">
                <c:forEach var="notification" items="${notifications}">
                    <a class="notification-row ${notification.read ? '' : 'unread'}"
                       href="${ctx}/notifications/open/${notification.id}">
                        <span class="notification-icon ${notification.type == 'GRADE' ? 'grade' : (notification.type == 'ASSIGNMENT' ? 'assignment' : (fn:startsWith(notification.type, 'JOIN') ? 'join' : 'announcement'))}">
                            <c:choose>
                                <c:when test="${notification.type == 'GRADE'}">A</c:when>
                                <c:when test="${notification.type == 'ASSIGNMENT'}">&#9998;</c:when>
                                <c:when test="${notification.type == 'JOIN_APPROVED'}">&#10003;</c:when>
                                <c:when test="${notification.type == 'JOIN_REJECTED'}">&#10005;</c:when>
                                <c:when test="${notification.type == 'JOIN_REQUEST'}">&#128101;</c:when>
                                <c:otherwise>&#128227;</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="notification-main">
                            <strong><c:out value="${notification.title}" /></strong>
                            <span><c:out value="${notification.message}" /></span>
                            <span class="notification-time"><c:out value="${notification.createdAt}" /></span>
                        </span>
                        <c:if test="${not notification.read}">
                            <span class="unread-dot" aria-label="Unread"></span>
                        </c:if>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
