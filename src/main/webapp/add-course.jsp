<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty courseFormLoaded}">
    <c:choose>
        <c:when test="${not empty param.id}">
            <c:redirect url="/courses?action=edit&id=${param.id}"/>
        </c:when>
        <c:otherwise>
            <c:redirect url="/courses?action=new"/>
        </c:otherwise>
    </c:choose>
</c:if>
<c:set var="activePage" value="${editMode ? 'courses' : 'add-course'}" scope="request"/>
<c:set var="pageTitle" value="${editMode ? 'Edit Course' : 'Add New Course'}" scope="request"/>
<c:set var="pageSubtitle" value="${editMode ? 'Update course information and duration' : 'Create a new academic program'}" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><c:out value="${editMode ? 'Edit Course' : 'Add Course'}"/> - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<div class="sms-wrapper">
    <%@ include file="/WEB-INF/includes/sidebar.jspf" %>

    <div class="sms-main">
        <%@ include file="/WEB-INF/includes/topbar.jspf" %>

        <main class="sms-content">
            <div class="row justify-content-center">
                <div class="col-lg-8">
                    <div class="mb-3">
                        <a href="${pageContext.request.contextPath}/courses?action=list" class="btn btn-sm btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Back to Courses
                        </a>
                    </div>

                    <div class="sms-card">
                        <div class="sms-card-header">
                            <h5 class="sms-card-title">
                                <i class="bi ${editMode ? 'bi-pencil-square' : 'bi-plus-square-fill'} text-primary"></i>
                                <c:out value="${editMode ? 'Edit Course Details' : 'Course Creation Form'}"/>
                            </h5>
                            <span class="badge bg-primary-subtle text-primary">Fields marked * are required</span>
                        </div>

                        <div class="sms-card-body">
                            <c:if test="${not empty errorMessage}">
                                <div class="alert alert-danger d-flex align-items-center gap-2" role="alert">
                                    <i class="bi bi-exclamation-triangle-fill"></i>
                                    <span><c:out value="${errorMessage}"/></span>
                                </div>
                            </c:if>

                            <form action="${pageContext.request.contextPath}/courses" method="post" class="needs-validation" novalidate>
                                <input type="hidden" name="action" value="${editMode ? 'update' : 'add'}">
                                <c:if test="${editMode}">
                                    <input type="hidden" name="id" value="${course.id}">
                                </c:if>

                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label for="courseCode" class="form-label">Course Code *</label>
                                        <input type="text" class="form-control" id="courseCode" name="courseCode"
                                               placeholder="e.g., BCA, BSC-CS, BTECH-IT"
                                               data-uppercase="true"
                                               pattern="[A-Za-z0-9_-]{2,20}"
                                               value="<c:out value='${course.courseCode}'/>"
                                               required maxlength="20">
                                        <div class="invalid-feedback">Course code must be 2–20 letters, digits, hyphens, or underscores.</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="duration" class="form-label">Duration *</label>
                                        <input type="text" class="form-control" id="duration" name="duration"
                                               placeholder="e.g., 3 Years, 4 Years, 6 Months"
                                               value="<c:out value='${course.duration}'/>"
                                               required maxlength="40">
                                        <div class="invalid-feedback">Please enter the course duration.</div>
                                    </div>

                                    <div class="col-12">
                                        <label for="courseName" class="form-label">Course Name *</label>
                                        <input type="text" class="form-control" id="courseName" name="courseName"
                                               placeholder="e.g., Bachelor of Computer Applications"
                                               value="<c:out value='${course.courseName}'/>"
                                               required minlength="2" maxlength="100">
                                        <div class="invalid-feedback">Please enter a valid course name (min 2 characters).</div>
                                    </div>

                                    <div class="col-12">
                                        <label for="description" class="form-label">Description (Optional)</label>
                                        <textarea class="form-control" id="description" name="description" rows="4"
                                                  placeholder="Brief overview of syllabus or objectives..."
                                                  maxlength="300"><c:out value="${course.description}"/></textarea>
                                        <div class="form-text">Maximum 300 characters.</div>
                                    </div>
                                </div>

                                <hr class="my-4">

                                <div class="d-flex justify-content-end gap-2 flex-wrap">
                                    <a href="${pageContext.request.contextPath}/courses?action=list" class="btn btn-light border">
                                        Cancel
                                    </a>
                                    <button type="submit" class="btn btn-primary px-4">
                                        <i class="bi bi-check2-circle me-1"></i>
                                        <c:out value="${editMode ? 'Update Course' : 'Save Course'}"/>
                                    </button>
                                </div>
                            </form>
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
