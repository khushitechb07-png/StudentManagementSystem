<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Error - Student Management System</title>
    <%@ include file="/WEB-INF/includes/head.jspf" %>
</head>
<body class="sms-login-body">
<div class="sms-card p-5 text-center shadow-lg" style="max-width:520px;width:100%;">
    <div class="mb-3">
        <span class="rounded-circle bg-primary-subtle text-primary d-inline-flex align-items-center justify-content-center" style="width:72px;height:72px;font-size:2rem;">
            <i class="bi bi-exclamation-octagon-fill"></i>
        </span>
    </div>
    <h2 class="fw-bold mb-2">
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode eq 404}">404 - Page Not Found</c:when>
            <c:otherwise>Something Went Wrong</c:otherwise>
        </c:choose>
    </h2>
    <p class="text-muted mb-4">
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode eq 404}">
                The page you requested could not be found. Please check the URL or return to the dashboard.
            </c:when>
            <c:otherwise>
                An unexpected error occurred while processing your request. Please try again.
            </c:otherwise>
        </c:choose>
    </p>
    <div class="d-flex justify-content-center gap-2">
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">
            <i class="bi bi-house-door me-1"></i>Go to Dashboard
        </a>
        <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-outline-secondary">
            Login Page
        </a>
    </div>
</div>
<%@ include file="/WEB-INF/includes/scripts.jspf" %>
</body>
</html>
