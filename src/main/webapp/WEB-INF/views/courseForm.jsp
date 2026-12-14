<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty course.id ? 'Create class' : 'Edit class'} - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>${empty course.id ? 'Create class' : 'Edit class'}</h1>
            <p>${empty course.id ? 'A class code will be generated automatically.' : 'Update the class details below.'}</p>
        </div>
        <a class="btn btn-outline" href="${ctx}/course/list">Cancel</a>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="form-card narrow">
        <form method="post" action="${ctx}/course/save">
            <c:if test="${not empty course.id}">
                <input type="hidden" name="id" value="${course.id}">
            </c:if>

            <div class="form-group">
                <label for="title">Class name <span class="required">*</span></label>
                <input type="text" id="title" name="title" value="<c:out value='${course.title}' />"
                       maxlength="120" required autofocus>
            </div>

            <div class="form-group">
                <label for="description">Description</label>
                <textarea id="description" name="description" maxlength="1000"
                          placeholder="What is this class about?"><c:out value="${course.description}" /></textarea>
            </div>

            <c:if test="${not empty course.classCode}">
                <div class="notice-box">
                    Class code: <strong><c:out value="${course.classCode}" /></strong> - share this code so others can join.
                </div>
            </c:if>

            <div class="form-actions">
                <a class="btn btn-outline" href="${ctx}/course/list">Cancel</a>
                <button class="btn btn-primary" type="submit">${empty course.id ? 'Create class' : 'Save changes'}</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
