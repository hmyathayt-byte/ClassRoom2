<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Change password - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="auth-wrap">
        <div class="auth-info">
            <h1>Choose a new password.</h1>
            <p>Your reset code was accepted. Enter and confirm a new password for your account.</p>
            <div class="auth-benefits">
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✓</div>
                    <div>
                        <strong>Code verified</strong>
                        <span>You reached this screen with a correct reset code.</span>
                    </div>
                </div>
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✓</div>
                    <div>
                        <strong>Hashed password</strong>
                        <span>Your new password will be stored as a BCrypt hash.</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="auth-card">
            <h2>Change password</h2>
            <p class="subtitle">Account: <c:out value="${resetEmail}" /></p>

            <%@ include file="messages.jsp" %>

            <form method="post" action="${ctx}/new-password">
                <div class="form-group">
                    <label for="newPassword">New password (6 digits)</label>
                    <input type="password" id="newPassword" name="newPassword" minlength="6" maxlength="6"
                           pattern="[0-9]{6}" inputmode="numeric" class="password-field" autocomplete="new-password" required autofocus>
                </div>
                <div class="form-group">
                    <label for="confirmPassword">Confirm new password (6 digits)</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" maxlength="6"
                           pattern="[0-9]{6}" inputmode="numeric" class="password-field" autocomplete="new-password" required>
                </div>
                <label class="show-password">
                    <input type="checkbox" onchange="togglePasswordGroup('password-field', this)">
                    Show passwords
                </label>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit" style="width:100%;">Save new password</button>
                </div>
            </form>

            <p class="auth-footer"><a href="${ctx}/forgot-password">Request another code</a></p>
        </div>
    </div>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>