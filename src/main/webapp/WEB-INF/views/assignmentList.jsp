<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Assignments - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Assignments</h1>
            <p>Classwork across all of your classes.</p>
        </div>
        <a class="btn btn-outline" href="${ctx}/course/list">Choose a class to add work</a>
    </div>

    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty assignments}">
            <div class="empty-state">
                <h3>No assignments yet</h3>
                <p>Open a class you own to create an assignment, or join a class to see its work here.</p>
                <a class="btn btn-primary" href="${ctx}/course/list">Go to classes</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="classwork-list">
                <c:forEach var="assignment" items="${assignments}">
                    <a class="classwork-item" href="${ctx}/assignment/detail/${assignment.id}">
                        <span class="classwork-icon">▤</span>
                        <span class="classwork-main">
                            <strong><c:out value="${assignment.title}" /></strong>
                            <span class="classwork-meta">
                                <c:out value="${courseTitles[assignment.id]}" />
                                · Due ${assignment.dueDateTimeText}
                                · ${assignment.maxMarks} marks
                            </span>
                        </span>
                        <c:choose>
                            <c:when test="${assignment.overdue}">
                                <span class="badge badge-red">Past due</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-blue">Open</span>
                            </c:otherwise>
                        </c:choose>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
