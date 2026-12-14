<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${assignment.title}" /> - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <%@ include file="messages.jsp" %>

    <div class="detail-header">
        <div>
            <p class="small" style="margin-bottom:6px;">
                <a href="${ctx}/course/detail/${course.id}"><c:out value="${course.title}" /></a>
            </p>
            <h1><c:out value="${assignment.title}" /></h1>
            <div class="detail-meta">
                <span>Due <strong>${assignment.dueDateTimeText}</strong></span>
                <span>${assignment.maxMarks} marks</span>
                <c:choose>
                    <c:when test="${assignment.overdue}">
                        <span class="badge badge-red">Past due</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge badge-blue">Open</span>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <c:if test="${isOwner}">
            <div class="page-actions">
                <a class="btn btn-outline btn-sm" href="${ctx}/assignment/edit/${assignment.id}">Edit</a>
                <a class="btn btn-danger btn-sm" href="${ctx}/assignment/delete/${assignment.id}"
                   onclick="return confirm('Delete this assignment and all submissions?');">Delete</a>
            </div>
        </c:if>
    </div>

    <c:if test="${not empty assignment.description}">
        <div class="panel" style="margin-bottom:20px;">
            <div class="panel-head"><h2>Instructions</h2></div>
            <div class="panel-body post-body"><c:out value="${assignment.description}" /></div>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${isOwner}">
            <div class="section-head">
                <h2>Submissions</h2>
                <span class="muted small">${fn:length(submissions)} submission${fn:length(submissions) == 1 ? '' : 's'}</span>
            </div>

            <c:choose>
                <c:when test="${empty submissions}">
                    <div class="empty-state">
                        <h3>No submissions yet</h3>
                        <p>Member answers will appear here as they submit the assignment.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr>
                                <th>Submitted by</th>
                                <th>Submitted</th>
                                <th>Answer</th>
                                <th>Status</th>
                                <th>Marks / Grade</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="submission" items="${submissions}">
                                <tr>
                                    <td><c:out value="${studentNames[submission.id]}" /></td>
                                    <td>${submission.submittedDate}</td>
                                    <td style="min-width:220px;">
                                        <div class="answer-box"><c:out value="${submission.answer}" /></div>
                                        <c:if test="${not empty submission.storedFileName}">
                                            <div class="file-link">
                                                <a href="${ctx}/submission/download/${submission.id}">
                                                    Download <c:out value="${submission.fileName}" />
                                                </a>
                                            </div>
                                        </c:if>
                                        <a class="small" href="${ctx}/submission/delete/${submission.id}"
                                           onclick="return confirm('Delete this submission?');">Delete submission</a>
                                    </td>
                                    <td>
                                        <span class="badge ${submission.status == 'GRADED' ? 'badge-green' : 'badge-blue'}">
                                            ${submission.status == 'GRADED' ? 'Graded' : 'Submitted'}
                                        </span>
                                    </td>
                                    <td style="min-width:170px;">
                                        <div class="current-grade">
                                            ${empty submission.marks ? 'No marks' : submission.marks}
                                            <c:if test="${not empty submission.grade}">
                                                · Grade ${submission.grade}
                                            </c:if>
                                        </div>
                                        <form class="grade-form" method="post" action="${ctx}/submission/grade">
                                            <input type="hidden" name="submissionId" value="${submission.id}">
                                            <input type="number" name="marks" min="0" max="${assignment.maxMarks}"
                                                   value="${empty submission.marks ? '' : submission.marks}"
                                                   placeholder="Marks" required>
                                            <select name="grade" required>
                                                <option value="">Grade</option>
                                                <option value="A" ${submission.grade == 'A' ? 'selected' : ''}>A</option>
                                                <option value="B" ${submission.grade == 'B' ? 'selected' : ''}>B</option>
                                                <option value="C" ${submission.grade == 'C' ? 'selected' : ''}>C</option>
                                                <option value="D" ${submission.grade == 'D' ? 'selected' : ''}>D</option>
                                            </select>
                                            <button class="btn btn-outline btn-sm" type="submit">Save</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:when>
        <c:otherwise>
            <div class="submission-box">
                <h3>Your work</h3>
                <c:choose>
                    <c:when test="${empty mySubmission}">
                        <p class="muted">You have not submitted this assignment yet.</p>
                        <a class="btn btn-primary" href="${ctx}/submission/new/${assignment.id}">Submit work</a>
                    </c:when>
                    <c:otherwise>
                        <div class="detail-meta" style="margin-bottom:12px;">
                            <span class="badge ${mySubmission.status == 'GRADED' ? 'badge-green' : 'badge-blue'}">
                                ${mySubmission.status == 'GRADED' ? 'Graded' : 'Submitted'}
                            </span>
                            <span>Submitted ${mySubmission.submittedDate}</span>
                        </div>
                        <c:choose>
                            <c:when test="${mySubmission.status == 'GRADED'}">
                                <div class="result-box">
                                    <strong>Marks: ${empty mySubmission.marks ? '—' : mySubmission.marks} / ${assignment.maxMarks}</strong>
                                    <strong>Grade: ${empty mySubmission.grade ? '—' : mySubmission.grade}</strong>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="result-box">Waiting for the class owner's marks and grade.</div>
                            </c:otherwise>
                        </c:choose>
                        <div class="answer-box"><c:out value="${mySubmission.answer}" /></div>
                        <c:if test="${not empty mySubmission.storedFileName}">
                            <div class="file-link">
                                <a href="${ctx}/submission/download/${mySubmission.id}">
                                    Download <c:out value="${mySubmission.fileName}" />
                                </a>
                            </div>
                        </c:if>
                        <div class="form-actions">
                            <a class="btn btn-outline" href="${ctx}/submission/new/${assignment.id}">Submit again</a>
                            <a class="btn btn-danger" href="${ctx}/submission/delete/${mySubmission.id}"
                               onclick="return confirm('Delete your submission?');">Delete</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
