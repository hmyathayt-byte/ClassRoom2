<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Something went wrong - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<div class="container">
    <div class="form-card narrow" style="margin-top:60px;text-align:center;">
        <div class="brand" style="justify-content:center;">
            <span class="brand-mark">C</span>
            <span>ClassRoom</span>
        </div>
        <h1 style="margin-top:20px;">Something went wrong</h1>
        <p class="muted">The page could not be loaded. Please go back and try again.</p>
        <a class="btn btn-primary" href="${ctx}/">Go to home</a>
    </div>
</div>
</body>
</html>
