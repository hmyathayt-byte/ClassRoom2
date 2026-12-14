<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${course.title}" /> - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <%@ include file="messages.jsp" %>

    <section class="course-banner color-${course.id % 5}">
        <div class="course-banner-top">
            <div>
                <h1><c:out value="${course.title}" /></h1>
                <p><c:out value="${course.description}" /></p>
            </div>
            <div class="course-banner-actions">
                <c:choose>
                    <c:when test="${isOwner}">
                        <a class="btn btn-outline btn-sm" href="${ctx}/course/edit/${course.id}">Edit class</a>
                        <a class="btn btn-danger btn-sm" href="${ctx}/course/delete/${course.id}"
                           onclick="return confirm('Delete this class and all of its work?');">Delete</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-outline btn-sm" href="${ctx}/course/leave/${course.id}"
                           onclick="return confirm('Leave this class?');">Leave class</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="course-meta">
            <span>Owner: <strong><c:out value="${teacher.name}" /></strong></span>
            <span>${fn:length(students)} member${fn:length(students) == 1 ? '' : 's'}</span>
            <c:if test="${isOwner}">
                <span>Class code:
                    <span class="code-chip large" id="classCode"><c:out value="${course.classCode}" /></span>
                    <button class="copy-code" id="copyCodeBtn" type="button" onclick="copyClassCode()">Copy</button>
                </span>
            </c:if>
            <c:if test="${isJoined}">
                <span class="badge badge-green">Joined</span>
            </c:if>
            <c:if test="${isOwner and not empty pendingJoinRequests}">
                <a class="badge badge-yellow" href="#joinRequests">
                    ${fn:length(pendingJoinRequests)} join request${fn:length(pendingJoinRequests) == 1 ? '' : 's'}
                </a>
            </c:if>
        </div>
    </section>

    <c:if test="${isOwner and not empty pendingJoinRequests}">
        <section id="joinRequests" class="panel" style="margin:0 0 20px;">
            <div class="panel-head">
                <h2>Join requests <span class="badge badge-yellow">${fn:length(pendingJoinRequests)} waiting</span></h2>
                <span class="muted small">Approve only people you recognize.</span>
            </div>
            <div class="panel-body">
                <div class="list">
                    <c:forEach var="request" items="${pendingJoinRequests}">
                        <div class="list-item">
                            <div class="list-item-main">
                                <strong><c:out value="${joinRequestUsers[request.userId].name}" /></strong>
                                <div class="list-item-meta">
                                    <c:out value="${joinRequestUsers[request.userId].email}" />
                                    · Requested ${request.requestedDate}
                                </div>
                            </div>
                            <div class="join-request-actions">
                                <form method="post" action="${ctx}/course/requests/${request.id}/approve">
                                    <button class="btn btn-primary btn-sm" type="submit">Approve</button>
                                </form>
                                <form method="post" action="${ctx}/course/requests/${request.id}/reject">
                                    <button class="btn btn-outline btn-sm" type="submit">Decline</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </section>
    </c:if>

    <nav class="tabs">
        <a class="tab" href="#stream">Stream</a>
        <a class="tab" href="#classwork">Classwork</a>
        <a class="tab" href="#files">Files</a>
        <a class="tab" href="#people">People</a>
    </nav>

    <div class="two-col">
        <div>
            <section id="stream" class="section">
                <div class="section-head">
                    <h2>Stream</h2>
                    <a class="small" href="${ctx}/announcement/list">All announcements</a>
                </div>

                <c:if test="${isOwner}">
                    <div class="composer">
                        <div class="avatar teacher"><c:out value="${fn:toUpperCase(fn:substring(sessionScope.loggedUser.name, 0, 1))}" /></div>
                        <form method="post" action="${ctx}/announcement/save">
                            <input type="hidden" name="courseId" value="${course.id}">
                            <textarea name="message" placeholder="Announce something to your class..." maxlength="2000" required></textarea>
                            <div class="form-actions" style="margin-top:0;">
                                <button class="btn btn-primary btn-sm" type="submit">Post</button>
                            </div>
                        </form>
                    </div>
                </c:if>

                <c:choose>
                    <c:when test="${empty announcements}">
                        <div class="empty-state">
                            <h3>No announcements yet</h3>
                            <p>${isOwner ? 'Post an update to get the conversation started.' : 'The class owner has not posted anything yet.'}</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="announcement" items="${announcements}">
                            <article class="post-card">
                                <div class="post-head">
                                    <span class="post-avatar"><c:out value="${fn:toUpperCase(fn:substring(announcementAuthors[announcement.id], 0, 1))}" /></span>
                                    <div>
                                        <strong><c:out value="${announcementAuthors[announcement.id]}" /></strong>
                                        <div class="post-meta">${announcement.postDate}</div>
                                    </div>
                                    <c:if test="${isOwner}">
                                        <div class="post-actions">
                                            <a class="btn btn-danger btn-sm" href="${ctx}/announcement/delete/${announcement.id}"
                                               onclick="return confirm('Delete this announcement?');">Delete</a>
                                        </div>
                                    </c:if>
                                </div>
                                <div class="post-body"><c:out value="${announcement.message}" /></div>
                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>

        <aside>
            <section class="panel" style="margin-bottom:20px;">
                <div class="panel-head">
                    <h2>Quick links</h2>
                </div>
                <div class="panel-body">
                    <div class="list">
                        <div class="list-item">
                            <div class="list-item-main">
                                <strong>Calendar</strong>
                                <div class="list-item-meta">See all due dates and times.</div>
                            </div>
                            <a class="btn btn-outline btn-sm" href="${ctx}/calendar">Open</a>
                        </div>
                        <div class="list-item">
                            <div class="list-item-main">
                                <strong>Assignments</strong>
                                <div class="list-item-meta">${fn:length(assignments)} piece${fn:length(assignments) == 1 ? '' : 's'} of classwork.</div>
                            </div>
                            <a class="btn btn-outline btn-sm" href="${ctx}/assignment/list">Open</a>
                        </div>
                    </div>
                </div>
            </section>
        </aside>
    </div>

    <section id="classwork" class="section">
        <div class="section-head">
            <h2>Classwork</h2>
            <c:if test="${isOwner}">
                <a class="btn btn-primary btn-sm" href="${ctx}/assignment/new/${course.id}">+ Create assignment</a>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty assignments}">
                <div class="empty-state">
                    <h3>No classwork yet</h3>
                    <p>${isOwner ? 'Create an assignment with a due date and time.' : 'Assignments will appear here when the class owner posts them.'}</p>
                    <c:if test="${isOwner}">
                        <a class="btn btn-primary" href="${ctx}/assignment/new/${course.id}">Create assignment</a>
                    </c:if>
                </div>
            </c:when>
            <c:otherwise>
                <div class="classwork-list">
                    <c:forEach var="assignment" items="${assignments}">
                        <a class="classwork-item" href="${ctx}/assignment/detail/${assignment.id}">
                            <span class="classwork-icon">▤</span>
                            <span class="classwork-main">
                                <strong><c:out value="${assignment.title}" /></strong>
                                <span class="classwork-meta">Due ${assignment.dueDateTimeText} · ${assignment.maxMarks} marks</span>
                            </span>
                            <c:choose>
                                <c:when test="${assignment.overdue}">
                                    <span class="badge badge-red">Past due</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-blue">Open</span>
                                </c:otherwise>
                            </c:choose>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section id="files" class="section">
        <div class="section-head">
            <h2>Class files</h2>
            <span class="muted small">ZIP files shared with the class</span>
        </div>

        <c:if test="${isOwner}">
            <div class="panel" style="margin-bottom:20px;">
                <div class="panel-head"><h2>Upload a ZIP file</h2></div>
                <div class="panel-body">
                    <form method="post" action="${ctx}/material/upload" enctype="multipart/form-data">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <div class="form-row">
                            <div class="form-group">
                                <label for="materialTitle">File title</label>
                                <input type="text" id="materialTitle" name="title" maxlength="160"
                                       placeholder="For example: Project resources">
                            </div>
                            <div class="form-group">
                                <label for="materialFile">ZIP file <span class="required">*</span></label>
                                <input type="file" id="materialFile" name="file" accept=".zip" required>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button class="btn btn-primary" type="submit">Upload file</button>
                        </div>
                    </form>
                </div>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${empty materials}">
                <div class="empty-state">
                    <h3>No files yet</h3>
                    <p>${isOwner ? 'Upload a ZIP file to share resources with the class.' : 'The class owner has not uploaded any files yet.'}</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>File</th>
                            <th>Uploaded</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="material" items="${materials}">
                            <tr>
                                <td>
                                    <strong><c:out value="${material.title}" /></strong>
                                    <div class="muted small"><c:out value="${material.originalFileName}" /></div>
                                </td>
                                <td>${material.uploadDate}</td>
                                <td class="actions-cell">
                                    <a class="btn btn-outline btn-sm"
                                       href="${ctx}/material/download/${material.id}">Download ZIP</a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section id="people" class="section">
        <div class="section-head">
            <h2>People</h2>
            <span class="muted small">${fn:length(students) + 1} member${fn:length(students) == 0 ? '' : 's'}</span>
        </div>

        <h3 class="muted small" style="text-transform:uppercase;letter-spacing:.5px;">Owner</h3>
        <div class="people-grid" style="margin-bottom:16px;">
            <div class="person-card">
                <span class="avatar teacher"><c:out value="${fn:toUpperCase(fn:substring(teacher.name, 0, 1))}" /></span>
                <div>
                    <strong><c:out value="${teacher.name}" /></strong>
                    <span>Class owner</span>
                </div>
            </div>
        </div>

        <h3 class="muted small" style="text-transform:uppercase;letter-spacing:.5px;">Members</h3>
        <c:choose>
            <c:when test="${empty students}">
                <p class="muted small">No one has joined yet. Share the class code to invite members.</p>
            </c:when>
            <c:otherwise>
                <div class="people-grid">
                    <c:forEach var="student" items="${students}">
                        <div class="person-card">
                            <span class="avatar"><c:out value="${fn:toUpperCase(fn:substring(student.name, 0, 1))}" /></span>
                            <div>
                                <strong><c:out value="${student.name}" /></strong>
                                <span>Member</span>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<script>
    function copyClassCode() {
        var code = document.getElementById('classCode').textContent.trim();
        var button = document.getElementById('copyCodeBtn');
        navigator.clipboard.writeText(code).then(function () {
            button.textContent = 'Copied';
            setTimeout(function () { button.textContent = 'Copy'; }, 1500);
        });
    }
</script>
</body>
</html>
