<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty formLoaded}">
    <c:redirect url="/students?action=new"/>
</c:if>
<c:set var="activePage" value="add-student" scope="request"/>
<c:set var="pageTitle" value="Add New Student" scope="request"/>
<c:set var="pageSubtitle" value="Register a new student in the system" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Add Student - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body>
<div class="sms-wrapper">
    <%@ include file="/WEB-INF/includes/sidebar.jspf" %>

    <div class="sms-main">
        <%@ include file="/WEB-INF/includes/topbar.jspf" %>

        <main class="sms-content">
            <div class="row justify-content-center">
                <div class="col-xl-10">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <a href="${pageContext.request.contextPath}/students?action=list" class="btn btn-sm btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Back to Students
                        </a>
                    </div>

                    <div class="sms-card">
                        <div class="sms-card-header">
                            <h5 class="sms-card-title"><i class="bi bi-person-plus-fill text-primary"></i>Student Registration Form</h5>
                            <span class="badge bg-primary-subtle text-primary">Fields marked * are required</span>
                        </div>
                        <div class="sms-card-body">
                            <c:if test="${not empty errorMessage}">
                                <div class="alert alert-danger d-flex align-items-center gap-2" role="alert">
                                    <i class="bi bi-exclamation-triangle-fill"></i>
                                    <span><c:out value="${errorMessage}"/></span>
                                </div>
                            </c:if>

                            <c:if test="${empty courses}">
                                <div class="alert alert-warning d-flex align-items-center justify-content-between flex-wrap gap-2">
                                    <span><i class="bi bi-info-circle-fill me-2"></i>No courses exist yet. Please add at least one course before registering a student.</span>
                                    <a href="${pageContext.request.contextPath}/courses?action=new" class="btn btn-sm btn-primary">Add Course</a>
                                </div>
                            </c:if>

                            <form action="${pageContext.request.contextPath}/students" method="post" class="needs-validation" novalidate>
                                <input type="hidden" name="action" value="add">

                                <div class="row g-3">
                                    <div class="col-md-6">
                                        <label for="fullName" class="form-label">Full Name *</label>
                                        <input type="text" class="form-control" id="fullName" name="fullName"
                                               placeholder="e.g., Aarav Sharma"
                                               value="<c:out value='${student.fullName}'/>"
                                               required minlength="2" maxlength="100">
                                        <div class="invalid-feedback">Please enter the student's full name (min 2 characters).</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="rollNumber" class="form-label">Roll Number *</label>
                                        <input type="text" class="form-control" id="rollNumber" name="rollNumber"
                                               placeholder="e.g., CS2026001"
                                               data-uppercase="true"
                                               pattern="[A-Za-z0-9_-]{3,20}"
                                               value="<c:out value='${student.rollNumber}'/>"
                                               required maxlength="20">
                                        <div class="invalid-feedback">Roll Number must be 3–20 letters, digits, hyphens, or underscores.</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="email" class="form-label">Email Address *</label>
                                        <input type="email" class="form-control" id="email" name="email"
                                               placeholder="e.g., aarav.sharma@college.edu"
                                               value="<c:out value='${student.email}'/>"
                                               required maxlength="100">
                                        <div class="invalid-feedback">Please provide a valid email address.</div>
                                    </div>

                                    <div class="col-md-6">
                                        <label for="phone" class="form-label">Phone Number *</label>
                                        <input type="tel" class="form-control" id="phone" name="phone"
                                               placeholder="e.g., 9876543210"
                                               data-phone-only="true"
                                               pattern="\+?[0-9\s\-]{10,16}"
                                               value="<c:out value='${student.phone}'/>"
                                               required maxlength="16">
                                        <div class="invalid-feedback">Please enter a valid 10–15 digit phone number.</div>
                                    </div>

                                    <div class="col-md-4">
                                        <label for="gender" class="form-label">Gender *</label>
                                        <select class="form-select" id="gender" name="gender" required>
                                            <option value="">-- Select Gender --</option>
                                            <option value="Male" ${student.gender eq 'Male' ? 'selected' : ''}>Male</option>
                                            <option value="Female" ${student.gender eq 'Female' ? 'selected' : ''}>Female</option>
                                            <option value="Other" ${student.gender eq 'Other' ? 'selected' : ''}>Other</option>
                                        </select>
                                        <div class="invalid-feedback">Please select a gender.</div>
                                    </div>

                                    <div class="col-md-4">
                                        <label for="courseId" class="form-label">Course *</label>
                                        <select class="form-select" id="courseId" name="courseId" required>
                                            <option value="">-- Select Course --</option>
                                            <c:forEach var="course" items="${courses}">
                                                <option value="${course.id}" ${student.courseId eq course.id ? 'selected' : ''}>
                                                    <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                        <div class="invalid-feedback">Please select a course.</div>
                                    </div>

                                    <div class="col-md-4">
                                        <label for="registrationDate" class="form-label">Registration Date *</label>
                                        <input type="date" class="form-control" id="registrationDate" name="registrationDate"
                                               value="<c:out value='${not empty student.registrationDate ? student.registrationDate : todayDate}'/>"
                                               required>
                                        <div class="invalid-feedback">Please choose a valid registration date.</div>
                                    </div>

                                    <div class="col-12">
                                        <label for="address" class="form-label">Address *</label>
                                        <textarea class="form-control" id="address" name="address" rows="3"
                                                  placeholder="Enter residential address"
                                                  required minlength="5" maxlength="255"><c:out value="${student.address}"/></textarea>
                                        <div class="invalid-feedback">Please enter an address (at least 5 characters).</div>
                                    </div>
                                </div>

                                <hr class="my-4">

                                <div class="d-flex justify-content-end gap-2 flex-wrap">
                                    <button type="reset" class="btn btn-light border">
                                        <i class="bi bi-arrow-counterclockwise me-1"></i>Reset
                                    </button>
                                    <button type="submit" class="btn btn-primary px-4" ${empty courses ? 'disabled' : ''}>
                                        <i class="bi bi-check2-circle me-1"></i>Save Student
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
