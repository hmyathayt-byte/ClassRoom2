<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Join class - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Request to join class</h1>
            <p>Enter the class code. The class owner must approve your request before you can enter.</p>
        </div>
        <a class="btn btn-outline" href="${ctx}/course/list">Back to classes</a>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="form-card narrow">
        <form method="post" action="${ctx}/course/join">
            <div class="form-group">
                <label for="code">Class code <span class="required">*</span></label>
                <input type="text" id="code" name="code" value="<c:out value='${code}' />"
                       maxlength="10" placeholder="Example: ABC2345" required autofocus
                       style="text-transform:uppercase;font-family:Consolas,monospace;font-size:18px;letter-spacing:2px;">
                <p class="help-text">Class codes are 7 characters and do not contain 0, 1, I or O.</p>
            </div>

            <div class="notice-box">
                Knowing the code is not enough. The class owner reviews every request to keep the class private,
                even if the code is shared by mistake.
            </div>

            <div class="form-actions">
                <a class="btn btn-outline" href="${ctx}/course/list">Cancel</a>
                <button class="btn btn-primary" type="submit">Send join request</button>
            </div>
        </form>
    </div>
</div>
</body>
</html>
