<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>New announcement - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>New announcement</h1>
            <p><c:out value="${course.title}" /></p>
        </div>
        <a class="btn btn-outline" href="${ctx}/course/detail/${course.id}">Cancel</a>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="form-card narrow">
        <form method="post" action="${ctx}/announcement/save">
            <input type="hidden" name="courseId" value="${course.id}">
            <c:if test="${not empty announcement.id}">
                <input type="hidden" name="id" value="${announcement.id}">
            </c:if>

            <div class="form-group">
                <label for="message">Message <span class="required">*</span></label>
                <textarea id="message" name="message" maxlength="2000" required autofocus
                          placeholder="Share an update with your class..."><c:out value="${announcement.message}" /></textarea>
            </div>

            <div class="form-actions">
                <a class="btn btn-outline" href="${ctx}/course/detail/${course.id}">Cancel</a>
                <button class="btn btn-primary" type="submit">Post announcement</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
