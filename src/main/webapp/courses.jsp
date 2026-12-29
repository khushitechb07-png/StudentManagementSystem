<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty coursesLoaded}">
    <c:redirect url="/courses?action=list"/>
</c:if>
<c:set var="activePage" value="courses" scope="request"/>
<c:set var="pageTitle" value="Course Management" scope="request"/>
<c:set var="pageSubtitle" value="Create, update, and manage academic courses" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Courses - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<div class="sms-wrapper">
    <%@ include file="/WEB-INF/includes/sidebar.jspf" %>

    <div class="sms-main">
        <%@ include file="/WEB-INF/includes/topbar.jspf" %>

        <main class="sms-content">
            <!-- Flash Alerts -->
            <c:if test="${not empty successMessage}">
                <div class="alert alert-success alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2" role="alert">
                    <i class="bi bi-check-circle-fill"></i>
                    <span><c:out value="${successMessage}"/></span>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-danger alert-dismissible fade show d-flex align-items-center gap-2" role="alert">
                    <i class="bi bi-exclamation-triangle-fill"></i>
                    <span><c:out value="${errorMessage}"/></span>
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <div class="sms-card">
                <div class="sms-card-header">
                    <h5 class="sms-card-title">
                        <i class="bi bi-journal-bookmark-fill text-primary"></i>Available Courses
                        <span class="badge bg-primary-subtle text-primary ms-1"><c:out value="${courses.size()}"/> total</span>
                    </h5>
                    <a href="${pageContext.request.contextPath}/courses?action=new" class="btn btn-sm btn-primary">
                        <i class="bi bi-plus-lg me-1"></i>Add New Course
                    </a>
                </div>

                <div class="table-responsive">
                    <c:choose>
                        <c:when test="${not empty courses}">
                            <table class="table sms-table align-middle">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Course Code</th>
                                        <th>Course Name</th>
                                        <th>Duration</th>
                                        <th>Enrolled Students</th>
                                        <th>Description</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="course" items="${courses}">
                                        <tr>
                                            <td class="text-muted fw-semibold">#<c:out value="${course.id}"/></td>
                                            <td><span class="badge-roll"><c:out value="${course.courseCode}"/></span></td>
                                            <td class="fw-semibold"><c:out value="${course.courseName}"/></td>
                                            <td class="text-nowrap"><i class="bi bi-clock text-primary me-1"></i><c:out value="${course.duration}"/></td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}/students?action=search&amp;courseId=${course.id}"
                                                   class="badge-course text-decoration-none">
                                                    <c:out value="${course.studentCount}"/> student(s)
                                                </a>
                                            </td>
                                            <td class="text-muted small" style="max-width:260px;">
                                                <c:choose>
                                                    <c:when test="${not empty course.description}">
                                                        <c:out value="${course.description}"/>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="fst-italic">No description</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end text-nowrap">
                                                <a href="${pageContext.request.contextPath}/courses?action=edit&amp;id=${course.id}"
                                                   class="btn btn-sm btn-outline-warning btn-action" title="Edit Course">
                                                    <i class="bi bi-pencil-square"></i>
                                                </a>
                                                <button type="button"
                                                        class="btn btn-sm btn-outline-danger btn-action"
                                                        title="Delete Course"
                                                        data-bs-toggle="modal"
                                                        data-bs-target="#deleteConfirmModal"
                                                        data-action-url="${pageContext.request.contextPath}/courses"
                                                        data-item-id="${course.id}"
                                                        data-item-type="course"
                                                        data-item-name="<c:out value='${course.courseCode} - ${course.courseName}'/>">
                                                    <i class="bi bi-trash3"></i>
                                                </button>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </c:when>
                        <c:otherwise>
                            <div class="sms-empty-state">
                                <i class="bi bi-journal-x"></i>
                                <h6 class="fw-bold">No courses available</h6>
                                <p class="small mb-3">Add your first academic course to begin enrolling students.</p>
                                <a href="${pageContext.request.contextPath}/courses?action=new" class="btn btn-primary btn-sm">
                                    <i class="bi bi-plus-lg me-1"></i>Add Course
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>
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
