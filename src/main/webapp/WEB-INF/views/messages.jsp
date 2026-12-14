<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<c:if test="${not empty error}">
    <div class="alert alert-error"><c:out value="${error}" /></div>
</c:if>
<c:if test="${not empty success}">
    <div class="alert alert-success"><c:out value="${success}" /></div>
</c:if>
<c:if test="${not empty info}">
    <div class="alert alert-info"><c:out value="${info}" /></div>
</c:if>
