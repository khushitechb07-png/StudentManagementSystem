package com.sms.controller;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Authentication Filter that protects all admin servlets and JSP pages.
 * Any unauthenticated request is redirected to login.jsp.
 * Also sets no-cache headers so logged-out users cannot press Back to view protected pages.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {
    "/dashboard", "/dashboard.jsp",
    "/students", "/add-student.jsp", "/view-students.jsp", "/edit-student.jsp", "/student-details.jsp",
    "/courses", "/courses.jsp", "/add-course.jsp"
})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No special initialization needed
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Prevent browser from caching protected pages after logout
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("admin") != null);

        if (isLoggedIn) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/login.jsp?error=unauthorized");
        }
    }

    @Override
    public void destroy() {
        // Nothing to clean up
    }
}
