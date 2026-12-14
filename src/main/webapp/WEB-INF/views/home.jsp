<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Home - ClassRoom</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<%@ include file="menu.jsp" %>

<div class="container">
    <%@ include file="messages.jsp" %>

    <c:choose>
        <c:when test="${empty sessionScope.loggedUser}">
            <div class="auth-wrap">
                <div class="auth-info">
                    <h1>Your classroom, organized.</h1>
                    <p>Classroom brings classes, announcements, assignments, due dates and grading into one simple place.</p>
                    <div class="auth-benefits">
                        <div class="auth-benefit">
                            <div class="auth-benefit-icon">+</div>
                            <div>
                                <strong>Create a class</strong>
                                <span>Share a class code, post announcements and grade submissions.</span>
                            </div>
                        </div>
                        <div class="auth-benefit">
                            <div class="auth-benefit-icon">#</div>
                            <div>
                                <strong>Join with a code</strong>
                                <span>See classwork, check the calendar and submit assignments online.</span>
                            </div>
                        </div>
                        <div class="auth-benefit">
                            <div class="auth-benefit-icon">✓</div>
                            <div>
                                <strong>One account</strong>
                                <span>Create and join classes from the same account, with BCrypt-secured passwords.</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="auth-card">
                    <h2>Welcome to Classroom</h2>
                    <p class="subtitle">Log in to continue to your classes.</p>
                    <a class="btn btn-primary" style="width:100%;" href="${ctx}/login">Log in</a>
                    <p class="auth-footer">New here? <a href="${ctx}/register">Create an account</a></p>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <div class="welcome">
                <div>
                    <h1>Welcome, <c:out value="${sessionScope.loggedUser.name}" /></h1>
                    <p>${todayText} · Here is what is happening in your classes.</p>
                </div>
                <span class="date-chip">${fn:length(myCourses)} ${fn:length(myCourses) == 1 ? 'class' : 'classes'}</span>
            </div>

            <div class="quick-actions">
                <a class="action-card" href="${ctx}/course/new">
                    <span class="action-icon">+</span>
                    <span><strong>Create a class</strong><span>Start a new classroom and invite people with a code.</span></span>
                </a>
                <a class="action-card" href="${ctx}/course/join">
                    <span class="action-icon">#</span>
                    <span><strong>Join a class</strong><span>Enter the class code shared by the class owner.</span></span>
                </a>
                <a class="action-card" href="${ctx}/calendar">
                    <span class="action-icon">▦</span>
                    <span><strong>Open calendar</strong><span>See every due date and time in one view.</span></span>
                </a>
            </div>

            <section class="section">
                <div class="section-head">
                    <h2>Your classes</h2>
                    <a href="${ctx}/course/list">View all</a>
                </div>

                <c:choose>
                    <c:when test="${empty myCourses}">
                        <div class="empty-state">
                            <h3>No classes yet</h3>
                            <p>Create your first class, or join one with a code from the class owner.</p>
                            <div class="empty-actions">
                                <a class="btn btn-primary" href="${ctx}/course/new">Create class</a>
                                <a class="btn btn-outline" href="${ctx}/course/join">Join class</a>
                            </div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="course-grid">
                            <c:forEach var="course" items="${myCourses}">
                                <a class="course-card color-${course.id % 5}" href="${ctx}/course/detail/${course.id}">
                                    <div>
                                        <h3><c:out value="${course.title}" /></h3>
                                        <p><c:out value="${course.description}" /></p>
                                    </div>
                                    <div class="course-card-bottom">
                                        <div class="teacher-line">
                                            Owner: <strong><c:out value="${teacherNames[course.id]}" /></strong>
                                        </div>
                                        <c:if test="${course.teacherId == sessionScope.loggedUser.id}">
                                            <span class="code-chip"><c:out value="${course.classCode}" /></span>
                                        </c:if>
                                    </div>
                                </a>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>

            <div class="two-col">
                <section class="panel">
                    <div class="panel-head">
                        <h2>Upcoming</h2>
                        <a class="small" href="${ctx}/assignment/list">All assignments</a>
                    </div>
                    <div class="panel-body">
                        <c:choose>
                            <c:when test="${empty upcoming}">
                                <p class="muted small">Nothing is due soon. Enjoy the breathing room.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="list">
                                    <c:forEach var="assignment" items="${upcoming}">
                                        <div class="list-item">
                                            <div class="list-item-main">
                                                <a href="${ctx}/assignment/detail/${assignment.id}"><strong><c:out value="${assignment.title}" /></strong></a>
                                                <div class="list-item-meta">
                                                    <c:out value="${upcomingCourseTitles[assignment.id]}" />
                                                </div>
                                            </div>
                                            <div class="due-date">
                                                <strong>${assignment.dueDateText}</strong>
                                                ${assignment.dueTimeText}
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>

                <section class="panel">
                    <div class="panel-head">
                        <h2>Recent announcements</h2>
                        <a class="small" href="${ctx}/announcement/list">All posts</a>
                    </div>
                    <div class="panel-body">
                        <c:choose>
                            <c:when test="${empty announcements}">
                                <p class="muted small">No announcements yet.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="list">
                                    <c:forEach var="announcement" items="${announcements}">
                                        <div class="list-item">
                                            <div class="list-item-main">
                                                <strong><c:out value="${courseTitles[announcement.courseId]}" /></strong>
                                                <div class="list-item-meta">
                                                    <c:out value="${authorNames[announcement.id]}" /> · ${announcement.postDate}
                                                </div>
                                                <div class="small" style="margin-top:4px;">
                                                    <c:out value="${fn:length(announcement.message) > 90 ? fn:substring(announcement.message, 0, 90) : announcement.message}" />
                                                    <c:if test="${fn:length(announcement.message) > 90}">...</c:if>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>
            </div>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
