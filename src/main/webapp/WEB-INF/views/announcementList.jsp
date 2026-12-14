<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Announcements - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Announcements</h1>
            <p>Updates from your classes.</p>
        </div>
    </div>

    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty announcements}">
            <div class="empty-state">
                <h3>No announcements yet</h3>
                <p>When someone posts an update in your classes, it will show up here.</p>
                <a class="btn btn-outline" href="${ctx}/course/list">Go to classes</a>
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach var="announcement" items="${announcements}">
                <article class="post-card">
                    <div class="post-head">
                        <span class="post-avatar"><c:out value="${fn:toUpperCase(fn:substring(authorNames[announcement.id], 0, 1))}" /></span>
                        <div>
                            <strong><c:out value="${authorNames[announcement.id]}" /></strong>
                            <div class="post-meta">
                                <a href="${ctx}/course/detail/${announcement.courseId}">
                                    <c:out value="${courseTitles[announcement.id]}" />
                                </a>
                                · ${announcement.postDate}
                            </div>
                        </div>
                        <c:if test="${canManageAnnouncements[announcement.id]}">
                            <div class="post-actions">
                                <a class="btn btn-danger btn-sm" href="${ctx}/announcement/delete/${announcement.id}"
                                   onclick="return confirm('Delete this announcement?');">Delete</a>
                            </div>
                        </c:if>
                    </div>
                    <div class="post-body"><c:out value="${announcement.message}" /></div>
                </article>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
