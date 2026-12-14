<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Forgot password - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="auth-wrap">
        <div class="auth-info">
            <h1>Reset your password.</h1>
            <p>Enter the email address on your account. We will send a six-digit reset code to your recovery email if one is set, or to your login email otherwise.</p>
            <div class="auth-benefits">
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✉</div>
                    <div>
                        <strong>Check your inbox</strong>
                        <span>The code goes to your recovery email if set, otherwise your login email. It expires after 10 minutes.</span>
                    </div>
                </div>
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✓</div>
                    <div>
                        <strong>New password</strong>
                        <span>Choose a new password after entering the code.</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="auth-card">
            <h2>Forgot password</h2>
            <p class="subtitle">Enter your login email. The code goes to your recovery email if set.</p>

            <%@ include file="messages.jsp" %>

            <form method="post" action="${ctx}/forgot-password">
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email"
                           value="<c:out value='${email}' />" autocomplete="email" maxlength="254"
                           required autofocus>
                </div>
                <button class="btn btn-primary" type="submit" style="width:100%;">Send reset code</button>
            </form>

            <c:if test="${codeSent}">
                <a class="btn btn-outline" style="width:100%;margin-top:12px;"
                   href="${ctx}/reset-password">I have my code</a>
            </c:if>

            <p class="auth-footer"><a href="${ctx}/login">Back to log in</a></p>
        </div>
    </div>
</div>
</body>
</html>
