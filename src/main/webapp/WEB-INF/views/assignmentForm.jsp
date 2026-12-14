<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty assignment.id ? 'Create assignment' : 'Edit assignment'} - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>${empty assignment.id ? 'Create assignment' : 'Edit assignment'}</h1>
            <p><c:out value="${course.title}" /></p>
        </div>
        <a class="btn btn-outline" href="${ctx}/course/detail/${course.id}">Cancel</a>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="form-card narrow">
        <form method="post" action="${ctx}/assignment/save">
            <input type="hidden" name="courseId" value="${course.id}">
            <c:if test="${not empty assignment.id}">
                <input type="hidden" name="id" value="${assignment.id}">
            </c:if>

            <div class="form-group">
                <label for="title">Title <span class="required">*</span></label>
                <input type="text" id="title" name="title" value="<c:out value='${assignment.title}' />"
                       maxlength="160" required autofocus>
            </div>

            <div class="form-group">
                <label for="description">Instructions</label>
                <textarea id="description" name="description" maxlength="2000"
                          placeholder="Explain what the class needs to do..."><c:out value="${assignment.description}" /></textarea>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="dueDate">Due date <span class="required">*</span></label>
                    <input type="date" id="dueDate" name="dueDate" value="${assignment.dueDate}" required>
                </div>
                <div class="form-group">
                    <label for="dueTime">Due time <span class="required">*</span></label>
                    <input type="time" id="dueTime" name="dueTime" value="${assignment.dueTime}" required>
                </div>
            </div>

            <div class="form-group">
                <label for="maxMarks">Maximum marks</label>
                <input type="number" id="maxMarks" name="maxMarks" min="1" max="10000"
                       value="${empty assignment.maxMarks ? 100 : assignment.maxMarks}">
            </div>

            <div class="form-actions">
                <a class="btn btn-outline" href="${ctx}/course/detail/${course.id}">Cancel</a>
                <button class="btn btn-primary" type="submit">${empty assignment.id ? 'Create assignment' : 'Save changes'}</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
