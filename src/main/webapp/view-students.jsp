<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty studentsLoaded}">
    <c:redirect url="/students?action=list"/>
</c:if>
<c:set var="activePage" value="students" scope="request"/>
<c:set var="pageTitle" value="Student Directory" scope="request"/>
<c:set var="pageSubtitle" value="View, search, edit, and manage all student records" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>View Students - Student Management System</title>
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

            <!-- Search & Filter Bar -->
            <div class="sms-card mb-4">
                <div class="sms-card-body">
                    <form action="${pageContext.request.contextPath}/students" method="get" class="row g-3 align-items-end">
                        <input type="hidden" name="action" value="search">

                        <div class="col-md-5">
                            <label for="keyword" class="form-label">Search by Name or Roll Number</label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-search"></i></span>
                                <input type="text" class="form-control" id="keyword" name="keyword"
                                       placeholder="Enter student name or roll no..."
                                       value="<c:out value='${keyword}'/>">
                            </div>
                        </div>

                        <div class="col-md-3">
                            <label for="courseId" class="form-label">Filter by Course</label>
                            <select class="form-select" id="courseId" name="courseId">
                                <option value="">All Courses</option>
                                <c:forEach var="course" items="${courses}">
                                    <option value="${course.id}" ${selectedCourseId eq course.id ? 'selected' : ''}>
                                        <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="col-md-4 d-flex gap-2">
                            <button type="submit" class="btn btn-primary">
                                <i class="bi bi-search me-1"></i>Search
                            </button>
                            <a href="${pageContext.request.contextPath}/students?action=list" class="btn btn-light border">
                                <i class="bi bi-x-lg me-1"></i>Clear
                            </a>
                            <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-success ms-auto">
                                <i class="bi bi-person-plus-fill me-1"></i>Add
                            </a>
                        </div>
                    </form>
                </div>
            </div>

            <!-- Students Table -->
            <div class="sms-card">
                <div class="sms-card-header">
                    <h5 class="sms-card-title">
                        <i class="bi bi-people-fill text-primary"></i>All Students
                        <span class="badge bg-primary-subtle text-primary ms-1"><c:out value="${totalMatching}"/> found</span>
                    </h5>
                    <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-sm btn-primary">
                        <i class="bi bi-person-plus me-1"></i>Add New Student
                    </a>
                </div>

                <div class="table-responsive">
                    <c:choose>
                        <c:when test="${not empty students}">
                            <table class="table sms-table align-middle">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Student</th>
                                        <th>Roll Number</th>
                                        <th>Phone</th>
                                        <th>Gender</th>
                                        <th>Course</th>
                                        <th>Registered</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="student" items="${students}">
                                        <tr>
                                            <td class="text-muted fw-semibold">#<c:out value="${student.id}"/></td>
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
                                            <td><c:out value="${student.phone}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${student.gender eq 'Male'}">
                                                        <span class="badge rounded-pill badge-male px-3 py-1">Male</span>
                                                    </c:when>
                                                    <c:when test="${student.gender eq 'Female'}">
                                                        <span class="badge rounded-pill badge-female px-3 py-1">Female</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge rounded-pill badge-other px-3 py-1"><c:out value="${student.gender}"/></span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <span class="badge-course" title="<c:out value='${student.courseName}'/>">
                                                    <c:out value="${student.courseCode}"/>
                                                </span>
                                            </td>
                                            <td class="text-muted small text-nowrap"><c:out value="${student.registrationDate}"/></td>
                                            <td class="text-end text-nowrap">
                                                <a href="${pageContext.request.contextPath}/students?action=view&amp;id=${student.id}"
                                                   class="btn btn-sm btn-outline-primary btn-action" title="View Details">
                                                    <i class="bi bi-eye"></i>
                                                </a>
                                                <a href="${pageContext.request.contextPath}/students?action=edit&amp;id=${student.id}"
                                                   class="btn btn-sm btn-outline-warning btn-action" title="Edit Student">
                                                    <i class="bi bi-pencil-square"></i>
                                                </a>
                                                <button type="button"
                                                        class="btn btn-sm btn-outline-danger btn-action"
                                                        title="Delete Student"
                                                        data-bs-toggle="modal"
                                                        data-bs-target="#deleteConfirmModal"
                                                        data-action-url="${pageContext.request.contextPath}/students"
                                                        data-item-id="${student.id}"
                                                        data-item-type="student"
                                                        data-item-name="<c:out value='${student.fullName} (${student.rollNumber})'/>">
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
                                <i class="bi bi-search"></i>
                                <h6 class="fw-bold">No matching students found</h6>
                                <p class="small mb-3">
                                    <c:choose>
                                        <c:when test="${not empty keyword or selectedCourseId > 0}">
                                            Try clearing your search filters or searching with a different name/roll number.
                                        </c:when>
                                        <c:otherwise>
                                            No students have been added yet. Click below to register your first student.
                                        </c:otherwise>
                                    </c:choose>
                                </p>
                                <a href="${pageContext.request.contextPath}/students?action=new" class="btn btn-primary btn-sm">
                                    <i class="bi bi-person-plus me-1"></i>Add Student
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
