<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create account - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="auth-wrap">
        <div class="auth-info">
            <h1>One account. Every classroom.</h1>
            <p>Create classes, join with a code, and switch between teaching and learning whenever you need.</p>
            <div class="auth-benefits">
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">+</div>
                    <div>
                        <strong>Create a class</strong>
                        <span>Share a class code, post announcements, set work and grade submissions.</span>
                    </div>
                </div>
                <div class="auth-benefit">
                    <div class="auth-benefit-icon">#</div>
                    <div>
                        <strong>Join a class</strong>
                        <span>Use a class code to follow the stream, calendar and assignments.</span>
                    </div>
                </div>
            </div>
        </div>

        <div class="auth-card">
            <h2>Create account</h2>
            <p class="subtitle">It takes less than a minute.</p>

            <%@ include file="messages.jsp" %>

            <form method="post" action="${ctx}/register">
                <div class="form-group">
                    <label for="name">Full name</label>
                    <input type="text" id="name" name="name" value="<c:out value='${user.name}' />"
                           autocomplete="name" required autofocus>
                </div>
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="<c:out value='${user.email}' />"
                           autocomplete="email" maxlength="254" required>
                    <p class="help-text">Use a real address. You can add a separate recovery email later in Settings.</p>
                </div>
                <div class="form-group">
                    <label for="password">Password (exactly 6 digits)</label>
                    <input type="password" id="password" name="password" minlength="6" maxlength="6"
                           pattern="[0-9]{6}" inputmode="numeric" autocomplete="new-password" required>
                    <label class="show-password">
                        <input type="checkbox" onchange="togglePassword('password', this)">
                        Show password
                    </label>
                    <p class="help-text">Exactly 6 digits. Stored as a BCrypt hash.</p>
                </div>

                <button class="btn btn-primary" type="submit" style="width:100%;">Create account</button>
            </form>

            <p class="auth-footer">Already have an account? <a href="${ctx}/login">Log in</a></p>
        </div>
    </div>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
