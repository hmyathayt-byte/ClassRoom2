<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Settings - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Settings</h1>
            <p>Manage your profile and password.</p>
        </div>
    </div>

    <%@ include file="messages.jsp" %>

    <div class="settings-grid">
        <section class="settings-card">
            <h2>Profile</h2>
            <p class="section-note">This is how your name appears in classes.</p>

            <form method="post" action="${ctx}/settings/profile">
                <div class="form-group">
                    <label for="name">Full name</label>
                    <input type="text" id="name" name="name" value="<c:out value='${user.name}' />" required>
                </div>
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="<c:out value='${user.email}' />"
                           readonly class="readonly-field">
                    <p class="help-text">Your email is used to log in and cannot be changed here.</p>
                </div>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">Save profile</button>
                </div>
            </form>
        </section>

        <section class="settings-card">
            <h2>Password recovery</h2>
            <p class="section-note">Choose another email address to receive password reset codes.</p>

            <form method="post" action="${ctx}/settings/recovery-email">
                <div class="form-group">
                    <label for="recoveryEmail">Recovery email</label>
                    <input type="email" id="recoveryEmail" name="recoveryEmail"
                           value="<c:out value='${user.recoveryEmail}' />" maxlength="254"
                           placeholder="another-address@gmail.com">
                    <p class="help-text">
                        If set, reset codes go here instead of your login email. Leave blank to remove it.
                    </p>
                </div>
                <div class="form-group">
                    <label for="recoveryCurrentPassword">Current password</label>
                    <input type="password" id="recoveryCurrentPassword" name="currentPassword"
                           class="password-field" autocomplete="current-password" required>
                    <p class="help-text">Required to confirm this security change.</p>
                </div>
                <label class="show-password">
                    <input type="checkbox" onchange="togglePasswordGroup('password-field', this)">
                    Show password
                </label>
                <div class="form-actions">
                    <button class="btn btn-primary" type="submit">Save recovery email</button>
                </div>
            </form>
        </section>

        <section class="settings-card">
            <h2>Password</h2>
            <p class="section-note">Passwords are stored as BCrypt hashes.</p>

            <form method="post" action="${ctx}/settings/password">
                <div class="form-group">
                    <label for="currentPassword">Current password</label>
                    <input type="password" id="currentPassword" name="currentPassword"
                           class="password-field" autocomplete="current-password" required>
                </div>
                <div class="form-group">
                    <label for="newPassword">New password (6 digits)</label>
                    <input type="password" id="newPassword" name="newPassword" minlength="6" maxlength="6"
                           pattern="[0-9]{6}" inputmode="numeric" class="password-field" autocomplete="new-password" required>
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
                    <button class="btn btn-primary" type="submit">Change password</button>
                </div>
            </form>
        </section>
    </div>

    <section class="settings-card" style="margin-top:18px;">
        <h2>Account</h2>
        <p class="section-note">Your account details at a glance.</p>
        <div class="account-row">
            <span>Avatar</span>
            <span class="avatar"><c:out value="${fn:toUpperCase(fn:substring(user.name, 0, 1))}" /></span>
        </div>
        <div class="account-row">
            <span>Name</span>
            <strong><c:out value="${user.name}" /></strong>
        </div>
        <div class="account-row">
            <span>Email</span>
            <strong><c:out value="${user.email}" /></strong>
        </div>
        <div class="account-row">
            <span>Recovery email</span>
            <strong>
                <c:choose>
                    <c:when test="${empty user.recoveryEmail}">Not set</c:when>
                    <c:otherwise><c:out value="${user.recoveryEmail}" /></c:otherwise>
                </c:choose>
            </strong>
        </div>
        <div class="account-row">
            <span>Classes</span>
            <span class="badge badge-blue">Create and join</span>
        </div>
    </section>
</div>
<script src="${ctx}/js/app.js"></script>
</body>
</html>
