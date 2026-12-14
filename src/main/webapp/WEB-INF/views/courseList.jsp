<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Classes - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Classes</h1>
            <p>Classes you own or have joined.</p>
        </div>
        <div class="page-actions">
            <a class="btn btn-outline" href="${ctx}/course/join">+ Join class</a>
            <a class="btn btn-primary" href="${ctx}/course/new">+ Create class</a>
        </div>
    </div>

    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty courses}">
            <div class="empty-state">
                <h3>No classes yet</h3>
                <p>Create a class and share its code, or enter a code to join someone else's class.</p>
                <div class="empty-actions">
                    <a class="btn btn-primary" href="${ctx}/course/new">Create class</a>
                    <a class="btn btn-outline" href="${ctx}/course/join">Join class</a>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <div class="course-grid">
                <c:forEach var="course" items="${courses}">
                    <a class="course-card color-${course.id % 5}" href="${ctx}/course/detail/${course.id}">
                        <div>
                            <h3><c:out value="${course.title}" /></h3>
                            <p><c:out value="${course.description}" /></p>
                        </div>
                        <div class="course-card-bottom">
                            <div class="teacher-line">
                                Owner: <strong><c:out value="${teacherNames[course.id]}" /></strong><br>
                                ${studentCounts[course.id]} member${studentCounts[course.id] == 1 ? '' : 's'}
                            </div>
                            <div class="course-card-side">
                                <c:choose>
                                    <c:when test="${course.teacherId == sessionScope.loggedUser.id}">
                                        <span class="code-chip"><c:out value="${course.classCode}" /></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-green">Joined</span>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${course.teacherId == sessionScope.loggedUser.id
                                        and pendingRequestCounts[course.id] gt 0}">
                                    <span class="badge badge-yellow">
                                        ${pendingRequestCounts[course.id]}
                                        request${pendingRequestCounts[course.id] == 1 ? '' : 's'}
                                    </span>
                                </c:if>
                            </div>
                        </div>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
