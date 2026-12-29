<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Redirect already-authenticated admins straight to the dashboard
    if (session != null && session.getAttribute("admin") != null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Admin Login - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body class="sms-login-body">

<div class="sms-login-card row g-0">
    <!-- Left Branding Panel -->
    <div class="col-lg-5 sms-login-visual d-none d-lg-flex">
        <div>
            <div class="d-flex align-items-center gap-3 mb-4">
                <img src="${pageContext.request.contextPath}/images/logo.svg" alt="SMS Logo" style="width:46px;height:46px;border-radius:12px;">
                <div>
                    <h4 class="fw-bold mb-0">SMS Portal</h4>
                    <small class="text-white-50">Student Management System</small>
                </div>
            </div>
            <h2 class="fw-bold lh-sm mb-3">Manage students &amp; courses effortlessly.</h2>
            <p class="text-white-50 mb-4">
                A clean, secure, MVC-based Java web portal built with Servlets, JSP, JDBC, and MySQL.
            </p>
        </div>

        <div class="position-relative" style="z-index:1;">
            <div class="sms-feature-pill">
                <i class="bi bi-people-fill"></i>
                <span>Complete Student CRUD &amp; Instant Search</span>
            </div>
            <div class="sms-feature-pill">
                <i class="bi bi-journal-bookmark-fill"></i>
                <span>Course Catalog &amp; Enrollment Tracking</span>
            </div>
            <div class="sms-feature-pill">
                <i class="bi bi-shield-lock-fill"></i>
                <span>Salted SHA-256 Auth &amp; Session Security</span>
            </div>
        </div>
    </div>

    <!-- Right Login Form -->
    <div class="col-lg-7 sms-login-form-pane">
        <div class="d-flex d-lg-none align-items-center gap-2 mb-4">
            <img src="${pageContext.request.contextPath}/images/logo.svg" alt="SMS Logo" style="width:38px;height:38px;">
            <span class="fw-bold fs-5 text-primary">Student Management System</span>
        </div>

        <h3 class="fw-bold mb-1">Welcome Back</h3>
        <p class="text-muted mb-4">Sign in with your administrator credentials to continue.</p>

        <!-- Error / Logout / Unauthorized Messages -->
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger d-flex align-items-center gap-2 py-2" role="alert">
                <i class="bi bi-exclamation-circle-fill"></i>
                <span><c:out value="${errorMessage}"/></span>
            </div>
        </c:if>

        <c:if test="${param.error eq 'unauthorized'}">
            <div class="alert alert-warning d-flex align-items-center gap-2 py-2" role="alert">
                <i class="bi bi-shield-exclamation"></i>
                <span>Please log in to access the administration portal.</span>
            </div>
        </c:if>

        <c:if test="${param.logout eq 'success'}">
            <div class="alert alert-success d-flex align-items-center gap-2 py-2" role="alert">
                <i class="bi bi-check-circle-fill"></i>
                <span>You have been signed out successfully.</span>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" class="needs-validation" novalidate>
            <div class="mb-3">
                <label for="username" class="form-label">Username</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="bi bi-person"></i></span>
                    <input type="text"
                           class="form-control"
                           id="username"
                           name="username"
                           placeholder="Enter admin username"
                           value="<c:out value='${enteredUsername}'/>"
                           required
                           minlength="3"
                           maxlength="30"
                           autocomplete="username"
                           autofocus>
                    <div class="invalid-feedback">Please enter your username (3–30 characters).</div>
                </div>
            </div>

            <div class="mb-4">
                <label for="password" class="form-label">Password</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="bi bi-lock"></i></span>
                    <input type="password"
                           class="form-control"
                           id="password"
                           name="password"
                           placeholder="Enter your password"
                           required
                           autocomplete="current-password">
                    <button class="btn btn-outline-secondary border" type="button" id="togglePasswordBtn" aria-label="Toggle password visibility">
                        <i class="bi bi-eye"></i>
                    </button>
                    <div class="invalid-feedback">Please enter your password.</div>
                </div>
            </div>

            <button type="submit" class="btn btn-primary w-100 py-2 fs-6 shadow-sm">
                <i class="bi bi-box-arrow-in-right me-2"></i>Sign In
            </button>
        </form>

        <div class="sms-demo-box mt-4">
            <div class="fw-bold mb-1"><i class="bi bi-info-circle-fill me-1"></i>Local Testing Admin Credentials</div>
            <div>Username: <code>admin</code> &nbsp;|&nbsp; Password: <code>admin123</code></div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/includes/scripts.jspf" %>
</body>
</html>
