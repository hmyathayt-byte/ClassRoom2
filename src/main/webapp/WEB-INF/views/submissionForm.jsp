<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Submit work - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Submit work</h1>
            <p><c:out value="${assignment.title}" /> · <c:out value="${course.title}" /></p>
        </div>
        <a class="btn btn-outline" href="${ctx}/assignment/detail/${assignment.id}">Cancel</a>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="form-card narrow">
        <div class="notice-box" style="margin-bottom:18px;">
            Due ${assignment.dueDateTimeText} · ${assignment.maxMarks} marks
        </div>

        <c:if test="${not empty submission.id}">
            <p class="help-text" style="margin-bottom:14px;">
                You already submitted this assignment. Saving again will replace your previous answer.
            </p>
        </c:if>

        <form method="post" action="${ctx}/submission/save" enctype="multipart/form-data">
            <input type="hidden" name="assignmentId" value="${assignment.id}">

            <div class="form-group">
                <label for="answer">Your answer</label>
                <textarea id="answer" name="answer" maxlength="10000" autofocus
                          placeholder="Type your answer here, or upload a file below..."><c:out value="${submission.answer}" /></textarea>
                <p class="help-text">You can type an answer, upload a file, or do both.</p>
            </div>

            <div class="form-group">
                <label for="file">Attach any file</label>
                <input type="file" id="file" name="file">
                <p class="help-text">
                    Choose any file type up to 10 MB.
                    To submit a whole folder, zip it first.
                </p>
                <c:if test="${not empty submission.storedFileName}">
                    <p class="help-text">
                        Current file:
                        <a href="${ctx}/submission/download/${submission.id}">
                            <c:out value="${submission.fileName}" />
                        </a>
                        (leave the file field empty to keep it)
                    </p>
                </c:if>
            </div>

            <div class="form-actions">
                <a class="btn btn-outline" href="${ctx}/assignment/detail/${assignment.id}">Cancel</a>
                <button class="btn btn-primary" type="submit">Submit</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
