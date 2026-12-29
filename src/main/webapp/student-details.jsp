<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty detailsLoaded}">
    <c:choose>
        <c:when test="${not empty param.id}">
            <c:redirect url="/students?action=view&id=${param.id}"/>
        </c:when>
        <c:otherwise>
            <c:redirect url="/students?action=list"/>
        </c:otherwise>
    </c:choose>
</c:if>
<c:set var="activePage" value="students" scope="request"/>
<c:set var="pageTitle" value="Student Details" scope="request"/>
<c:set var="pageSubtitle" value="Complete profile and enrollment information" scope="request"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><c:out value="${student.fullName}"/> - Student Details</title>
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
                    <!-- Flash Message -->
                    <c:if test="${not empty successMessage}">
                        <div class="alert alert-success alert-dismissible fade show alert-auto-dismiss d-flex align-items-center gap-2 no-print" role="alert">
                            <i class="bi bi-check-circle-fill"></i>
                            <span><c:out value="${successMessage}"/></span>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>

                    <div class="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2 no-print">
                        <a href="${pageContext.request.contextPath}/students?action=list" class="btn btn-sm btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Back to Directory
                        </a>
                        <div class="d-flex gap-2">
                            <button type="button" onclick="window.print()" class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-printer me-1"></i>Print Profile
                            </button>
                            <a href="${pageContext.request.contextPath}/students?action=edit&amp;id=${student.id}" class="btn btn-sm btn-warning">
                                <i class="bi bi-pencil-square me-1"></i>Edit
                            </a>
                            <button type="button"
                                    class="btn btn-sm btn-danger"
                                    data-bs-toggle="modal"
                                    data-bs-target="#deleteConfirmModal"
                                    data-action-url="${pageContext.request.contextPath}/students"
                                    data-item-id="${student.id}"
                                    data-item-type="student"
                                    data-item-name="<c:out value='${student.fullName} (${student.rollNumber})'/>">
                                <i class="bi bi-trash3 me-1"></i>Delete
                            </button>
                        </div>
                    </div>

                    <div class="sms-card">
                        <!-- Profile Header -->
                        <div class="sms-profile-banner">
                            <div class="d-flex align-items-center gap-4 flex-wrap">
                                <div class="sms-avatar sms-avatar-lg bg-white text-primary border-white shadow-sm">
                                    <c:out value="${student.initials}"/>
                                </div>
                                <div>
                                    <div class="d-flex align-items-center gap-2 flex-wrap mb-1">
                                        <h3 class="fw-bold mb-0"><c:out value="${student.fullName}"/></h3>
                                        <span class="badge bg-light text-primary fw-bold px-3 py-1">
                                            <c:out value="${student.rollNumber}"/>
                                        </span>
                                    </div>
                                    <div class="text-white-50 mb-1">
                                        <i class="bi bi-mortarboard-fill me-1"></i>
                                        <c:out value="${student.courseCode}"/> &mdash; <c:out value="${student.courseName}"/>
                                    </div>
                                    <div class="small text-white-50">
                                        <i class="bi bi-envelope-fill me-1"></i><c:out value="${student.email}"/>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <!-- Profile Body -->
                        <div class="sms-card-body">
                            <h6 class="text-uppercase text-muted fw-bold small mb-3">
                                <i class="bi bi-person-vcard text-primary me-1"></i>Personal &amp; Academic Information
                            </h6>

                            <div class="row g-3">
                                <div class="col-md-4">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Student ID</div>
                                        <div class="sms-detail-value">#<c:out value="${student.id}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-4">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Roll Number</div>
                                        <div class="sms-detail-value text-primary"><c:out value="${student.rollNumber}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-4">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Registration Date</div>
                                        <div class="sms-detail-value"><c:out value="${student.registrationDate}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Full Name</div>
                                        <div class="sms-detail-value"><c:out value="${student.fullName}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Gender</div>
                                        <div class="sms-detail-value"><c:out value="${student.gender}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Email Address</div>
                                        <div class="sms-detail-value"><c:out value="${student.email}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Phone Number</div>
                                        <div class="sms-detail-value"><c:out value="${student.phone}"/></div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Enrolled Course</div>
                                        <div class="sms-detail-value">
                                            <c:out value="${student.courseCode}"/> &mdash; <c:out value="${student.courseName}"/>
                                        </div>
                                    </div>
                                </div>

                                <div class="col-md-6">
                                    <div class="sms-detail-item">
                                        <div class="sms-detail-label">Residential Address</div>
                                        <div class="sms-detail-value"><c:out value="${student.address}"/></div>
                                    </div>
                                </div>
                            </div>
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
