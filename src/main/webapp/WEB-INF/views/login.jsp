<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Log in - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="auth-wrap">
        <div class="auth-info">
            <h1>Welcome back.</h1>
            <p>Log in to see your classes, upcoming work and everything posted in your classrooms.</p>
            <div class="auth-benefits">
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">▦</div>
                    <div>
                        <strong>One calendar</strong>
                        <span>Every due date and time, all in one place.</span>
                    </div>
                </div>
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">✓</div>
                    <div>
                        <strong>Simple classwork</strong>
                        <span>Announcements, assignments and submissions without the clutter.</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="auth-card">
            <h2>Log in</h2>
            <p class="subtitle">Use the email and password you registered with.</p>

            <%@ include file="messages.jsp" %>

            <form method="post" action="${ctx}/login">
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="<c:out value='${email}' />"
                           autocomplete="email" required autofocus>
                </div>
                <div class="form-group">
                    <label for="password">Password (6 digits)</label>
                    <input type="password" id="password" name="password" minlength="6" maxlength="6"
                           pattern="[0-9]{6}" inputmode="numeric" autocomplete="current-password" required>
                    <label class="show-password">
                        <input type="checkbox" onchange="togglePassword('password', this)">
                        Show password
                    </label>
                </div>
                <button class="btn btn-primary" type="submit" style="width:100%;">Log in</button>
            </form>

            <p class="auth-footer">
                <a href="${ctx}/forgot-password">Forgot password?</a>
                <span>New to Classroom? <a href="${ctx}/register">Create an account</a></span>
            </p>
        </div>
    </div>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
