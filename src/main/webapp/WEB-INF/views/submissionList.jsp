<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Submissions - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <div class="page-head">
        <div>
            <h1>Submissions</h1>
            <p>Your submissions and work submitted to classes you own.</p>
        </div>
    </div>

    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty submissions}">
            <div class="empty-state">
                <h3>No submissions yet</h3>
                <p>Open an assignment to submit work, or wait for members of your classes to submit.</p>
                <a class="btn btn-outline" href="${ctx}/assignment/list">View assignments</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Assignment</th>
                        <th>Class</th>
                        <th>Submitted by</th>
                        <th>Submitted</th>
                        <th>Status</th>
                        <th>Marks</th>
                        <th>Grade</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="submission" items="${submissions}">
                        <tr>
                            <td>
                                <a href="${ctx}/assignment/detail/${submission.assignmentId}">
                                    <c:out value="${assignmentTitles[submission.id]}" />
                                </a>
                            </td>
                            <td><c:out value="${courseTitles[submission.id]}" /></td>
                            <td><c:out value="${studentNames[submission.id]}" /></td>
                            <td>${submission.submittedDate}</td>
                            <td>
                                <span class="badge ${submission.status == 'GRADED' ? 'badge-green' : 'badge-blue'}">
                                    ${submission.status == 'GRADED' ? 'Graded' : 'Submitted'}
                                </span>
                            </td>
                            <td>${empty submission.marks ? '—' : submission.marks}</td>
                            <td>${empty submission.grade ? '—' : submission.grade}</td>
                            <td class="actions-cell">
                                <c:if test="${not empty submission.storedFileName}">
                                    <a class="btn btn-outline btn-sm" href="${ctx}/submission/download/${submission.id}">File</a>
                                </c:if>
                                <a class="btn btn-outline btn-sm" href="${ctx}/assignment/detail/${submission.assignmentId}">Open</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
