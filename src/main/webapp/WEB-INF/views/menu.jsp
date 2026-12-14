<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<c:choose>
    <c:when test="${not empty sessionScope.loggedUser}">
        <aside class="sidebar">
            <a class="brand" href="${pageContext.request.contextPath}/">
                <span class="brand-mark">C</span>
                <span>ClassRoom</span>
            </a>

            <nav class="sidebar-nav">
                <a class="nav-link ${fn:endsWith(pageContext.request.requestURI, '/') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M3 10.5 12 3l9 7.5"></path>
                        <path d="M5 9.5V21h14V9.5"></path>
                    </svg>
                    Home
                </a>
                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/notifications') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/notifications">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9"></path>
                        <path d="M10 21h4"></path>
                    </svg>
                    Notifications
                    <c:if test="${unreadNotificationCount > 0}">
                        <span class="nav-badge">${unreadNotificationCount > 99 ? '99+' : unreadNotificationCount}</span>
                    </c:if>
                </a>
                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/course') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/course/list">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M4 4.5A2.5 2.5 0 0 1 6.5 2H20v18H6.5A2.5 2.5 0 0 0 4 22V4.5Z"></path>
                        <path d="M4 17.5A2.5 2.5 0 0 1 6.5 15H20"></path>
                    </svg>
                    Classes
                </a>
                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/calendar') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/calendar">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <rect x="3" y="5" width="18" height="16" rx="2"></rect>
                        <path d="M16 3v4M8 3v4M3 10h18"></path>
                    </svg>
                    Calendar
                </a>
                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/assignment') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/assignment/list">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M9 3h6l1 2h3v16H5V5h3l1-2Z"></path>
                        <path d="M9 11h6M9 15h6"></path>
                    </svg>
                    Assignments
                </a>
                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/submission') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/submission/list">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M4 4h16v16H4z"></path>
                        <path d="m8 12 2.5 2.5L16 9"></path>
                    </svg>
                    Submissions
                </a>

                <div class="nav-separator"></div>

                <a class="nav-link ${fn:contains(pageContext.request.requestURI, '/settings') ? 'active' : ''}"
                   href="${pageContext.request.contextPath}/settings">
                    <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
                        <circle cx="12" cy="12" r="3"></circle>
                        <path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1-2.8 2.8-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.6v.2h-4V21a1.7 1.7 0 0 0-1-1.6 1.7 1.7 0 0 0-1.9.3l-.1.1L4.2 17l.1-.1a1.7 1.7 0 0 0 .3-1.9A1.7 1.7 0 0 0 3 14H2.8v-4H3a1.7 1.7 0 0 0 1.6-1 1.7 1.7 0 0 0-.3-1.9L4.2 7 7 4.2l.1.1A1.7 1.7 0 0 0 9 4.6a1.7 1.7 0 0 0 1-1.6v-.2h4V3a1.7 1.7 0 0 0 1 1.6 1.7 1.7 0 0 0 1.9-.3l.1-.1L19.8 7l-.1.1a1.7 1.7 0 0 0-.3 1.9 1.7 1.7 0 0 0 1.6 1h.2v4H21a1.7 1.7 0 0 0-1.6 1Z"></path>
                    </svg>
                    Settings
                </a>
            </nav>

            <div class="sidebar-footer">
                <div class="avatar">${fn:toUpperCase(fn:substring(sessionScope.loggedUser.name, 0, 1))}</div>
                <div class="sidebar-user">
                    <div class="sidebar-user-name"><c:out value="${sessionScope.loggedUser.name}" /></div>
                    <div class="sidebar-user-role"><c:out value="${sessionScope.loggedUser.email}" /></div>
                </div>
                <a class="logout-link" href="${pageContext.request.contextPath}/logout" title="Log out">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path>
                        <path d="m16 17 5-5-5-5M21 12H9"></path>
                    </svg>
                </a>
            </div>
        </aside>
    </c:when>
    <c:otherwise>
        <header class="public-nav">
            <a class="brand" href="${pageContext.request.contextPath}/">
                <span class="brand-mark">C</span>
                <span>ClassRoom</span>
            </a>
            <div class="public-nav-links">
                <a class="btn btn-ghost" href="${pageContext.request.contextPath}/login">Log in</a>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/register">Create account</a>
            </div>
        </header>
    </c:otherwise>
</c:choose>
