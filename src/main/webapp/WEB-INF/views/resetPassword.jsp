<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enter reset code - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="auth-wrap">
        <div class="auth-info">
            <h1>Enter your reset code.</h1>
            <p>Enter the six-digit code we emailed to the address on file. If the code is correct, you will go to the password change screen.</p>
            <div class="auth-benefits">
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">#</div>
                    <div>
                        <strong>Check your email</strong>
                        <span>The code must be correct before you can change your password.</span>
                    </div>
                </div>
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✓</div>
                    <div>
                        <strong>Then new password</strong>
                        <span>After verification, you will choose a new password.</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="auth-card">
            <h2>Enter reset code</h2>
            <p class="subtitle">Verify the code to continue.</p>

            <%@ include file="messages.jsp" %>

            <form method="post" action="${ctx}/reset-password">
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email"
                           value="<c:out value='${resetEmail}' />" readonly class="readonly-field" required>
                </div>
                <div class="form-group">
                    <label for="code">Reset code</label>
                    <input type="text" id="code" name="code" value="<c:out value='${code}' />"
                           inputmode="numeric" maxlength="6" pattern="[0-9]{6}" required autofocus>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit" style="width:100%;">Verify code</button>
                </div>
            </form>

            <p class="auth-footer"><a href="${ctx}/forgot-password">Request another code</a></p>
        </div>
    </div>
</div>
</body>
</html>