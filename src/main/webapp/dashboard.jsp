<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:if test="${empty dashboardLoaded}">
    <c:redirect url="/dashboard"/>
</c:if>
<c:set var="activePage" value="dashboard" scope="request"/>
<c:set var="pageTitle" value="Dashboard" scope="request"/>
<c:set var="pageSubtitle" value="Overview of students, courses, and registrations" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Dashboard - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<div class="sms-wrapper">
    <%@ include file="/WEB-INF/includes/sidebar.jspf" %>

    <div class="sms-main">
        <%@ include file="/WEB-INF/includes/topbar.jspf" %>

        <main class="sms-content">
            <!-- Hero Welcome Banner -->
            <div class="sms-hero-banner mb-4">
                <div class="row align-items-center g-3 position-relative" style="z-index:1;">
                    <div class="col-md-8">
                        <h3 class="fw-bold mb-1">Welcome back, <c:out value="${sessionScope.adminName}" default="Administrator"/>!</h3>
                        <p class="mb-0">Here is the live snapshot of student enrollments and courses directly from MySQL.</p>
                    </div>
                    <div class="col-md-4 text-md-end">
                        <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-light text-primary fw-bold shadow-sm">
                            <i class="bi bi-person-plus-fill me-1"></i> Add New Student
                        </a>
                    </div>
                </div>
            </div>

            <!-- Live Stat Cards -->
            <div class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-3">
                    <div class="sms-stat-card">
                        <div>
                            <div class="sms-stat-label">Total Students</div>
                            <div class="sms-stat-value"><c:out value="${totalStudents}"/></div>
                            <div class="sms-stat-note"><i class="bi bi-database-check text-primary me-1"></i>Live database count</div>
                        </div>
                        <div class="sms-stat-icon icon-blue">
                            <i class="bi bi-people-fill"></i>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="sms-stat-card">
                        <div>
                            <div class="sms-stat-label">Total Courses</div>
                            <div class="sms-stat-value"><c:out value="${totalCourses}"/></div>
                            <div class="sms-stat-note"><i class="bi bi-mortarboard text-primary me-1"></i>Active programs</div>
                        </div>
                        <div class="sms-stat-icon icon-indigo">
                            <i class="bi bi-journal-bookmark-fill"></i>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="sms-stat-card">
                        <div>
                            <div class="sms-stat-label">Male / Female</div>
                            <div class="sms-stat-value fs-3"><c:out value="${maleCount}"/> / <c:out value="${femaleCount}"/></div>
                            <div class="sms-stat-note">Other: <c:out value="${otherCount}"/></div>
                        </div>
                        <div class="sms-stat-icon icon-cyan">
                            <i class="bi bi-pie-chart-fill"></i>
                        </div>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="sms-stat-card">
                        <div>
                            <div class="sms-stat-label">This Month</div>
                            <div class="sms-stat-value"><c:out value="${newThisMonth}"/></div>
                            <div class="sms-stat-note"><i class="bi bi-calendar-check text-success me-1"></i>New registrations</div>
                        </div>
                        <div class="sms-stat-icon icon-emerald">
                            <i class="bi bi-person-check-fill"></i>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Quick Actions -->
            <div class="sms-card mb-4">
                <div class="sms-card-header">
                    <h5 class="sms-card-title"><i class="bi bi-lightning-charge-fill text-primary"></i>Quick Actions</h5>
                </div>
                <div class="sms-card-body">
                    <div class="row g-3">
                        <div class="col-sm-6 col-lg-3">
                            <a href="${pageContext.request.contextPath}/students?action=new" class="sms-quick-btn">
                                <i class="bi bi-person-plus-fill"></i>
                                <span>Add Student</span>
                            </a>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <a href="${pageContext.request.contextPath}/students?action=list" class="sms-quick-btn">
                                <i class="bi bi-search"></i>
                                <span>Search Students</span>
                            </a>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <a href="${pageContext.request.contextPath}/courses?action=new" class="sms-quick-btn">
                                <i class="bi bi-plus-square-fill"></i>
                                <span>Add Course</span>
                            </a>
                        </div>
                        <div class="col-sm-6 col-lg-3">
                            <a href="${pageContext.request.contextPath}/courses?action=list" class="sms-quick-btn">
                                <i class="bi bi-journal-text"></i>
                                <span>View Courses</span>
                            </a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Recent Students & Statistics -->
            <div class="row g-4">
                <!-- Recently Registered Students -->
                <div class="col-xl-8">
                    <div class="sms-card h-100">
                        <div class="sms-card-header">
                            <h5 class="sms-card-title"><i class="bi bi-clock-history text-primary"></i>Recently Registered Students</h5>
                            <a href="${pageContext.request.contextPath}/students?action=list" class="btn btn-sm btn-outline-primary">
                                View All <i class="bi bi-arrow-right ms-1"></i>
                            </a>
                        </div>
                        <div class="table-responsive">
                            <c:choose>
                                <c:when test="${not empty recentStudents}">
                                    <table class="table sms-table align-middle">
                                        <thead>
                                            <tr>
                                                <th>Student</th>
                                                <th>Roll No</th>
                                                <th>Course</th>
                                                <th>Registered</th>
                                                <th class="text-end">Action</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="student" items="${recentStudents}">
                                                <tr>
                                                    <td>
                                                        <div class="d-flex align-items-center gap-2">
                                                            <span class="sms-avatar"><c:out value="${student.initials}"/></span>
                                                            <div>
                                                                <div class="fw-semibold"><c:out value="${student.fullName}"/></div>
                                                                <div class="text-muted small"><c:out value="${student.email}"/></div>
                                                            </div>
                                                        </div>
                                                    </td>
                                                    <td><span class="badge-roll"><c:out value="${student.rollNumber}"/></span></td>
                                                    <td><span class="badge-course"><c:out value="${student.courseCode}"/></span></td>
                                                    <td class="text-muted small"><c:out value="${student.registrationDate}"/></td>
                                                    <td class="text-end">
                                                        <a href="${pageContext.request.contextPath}/students?action=view&amp;id=${student.id}"
                                                           class="btn btn-sm btn-outline-primary btn-action" title="View Details">
                                                            <i class="bi bi-eye"></i>
                                                        </a>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </c:when>
                                <c:otherwise>
                                    <div class="sms-empty-state">
                                        <i class="bi bi-people"></i>
                                        <h6 class="fw-bold">No students registered yet</h6>
                                        <p class="small mb-3">Start by adding your first student to see live statistics here.</p>
                                        <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-primary btn-sm">
                                            <i class="bi bi-person-plus me-1"></i>Add Student
                                        </a>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>

                <!-- Student Statistics by Course & Gender -->
                <div class="col-xl-4">
                    <div class="sms-card h-100">
                        <div class="sms-card-header">
                            <h5 class="sms-card-title"><i class="bi bi-bar-chart-fill text-primary"></i>Student Statistics</h5>
                        </div>
                        <div class="sms-card-body">
                            <h6 class="small fw-bold text-uppercase text-muted mb-3">Enrollment by Course</h6>
                            <c:choose>
                                <c:when test="${not empty courseStats}">
                                    <c:forEach var="entry" items="${courseStats}">
                                        <c:set var="pct" value="${totalStudents > 0 ? (entry.value * 100 / totalStudents) : 0}"/>
                                        <div class="mb-3">
                                            <div class="d-flex justify-content-between small mb-1">
                                                <span class="fw-semibold text-truncate pe-2"><c:out value="${entry.key}"/></span>
                                                <span class="text-primary fw-bold text-nowrap"><c:out value="${entry.value}"/></span>
                                            </div>
                                            <div class="sms-progress">
                                                <div class="sms-progress-bar" style="width: ${pct}%;"></div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <p class="text-muted small mb-0">No courses available yet.</p>
                                </c:otherwise>
                            </c:choose>

                            <hr class="my-4">

                            <h6 class="small fw-bold text-uppercase text-muted mb-3">Gender Breakdown</h6>
                            <c:forEach var="g" items="${genderStats}">
                                <c:set var="gPct" value="${totalStudents > 0 ? (g.value * 100 / totalStudents) : 0}"/>
                                <div class="d-flex align-items-center justify-content-between py-2 border-bottom">
                                    <span class="fw-medium"><c:out value="${g.key}"/></span>
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="fw-bold"><c:out value="${g.value}"/></span>
                                        <span class="badge bg-light text-secondary border" style="min-width:48px;">
                                            <fmt:formatNumber value="${gPct}" maxFractionDigits="0"/>%
                                        </span>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <footer class="sms-footer d-flex justify-content-between flex-wrap gap-2">
            <span>&copy; 2026 Student Management System (SMS)</span>
            <span>Built with Java Servlets, JSP, JDBC &amp; MySQL</span>
        </footer>
    </div>
</div>

<%@ include file="/WEB-INF/includes/scripts.jspf" %>
</body>
</html>
