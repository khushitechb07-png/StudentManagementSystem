package com.sms.controller;

import com.sms.dao.CourseDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Course;
import com.sms.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Controller Servlet for the Admin Dashboard.
 * Fetches live statistics directly from MySQL (no hardcoded values).
 * URL Mapping: /dashboard
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private StudentDAO studentDAO;
    private CourseDAO courseDAO;

    @Override
    public void init() {
        studentDAO = new StudentDAO();
        courseDAO = new CourseDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int totalStudents = studentDAO.getTotalCount();
        int totalCourses = courseDAO.getTotalCount();
        int newThisMonth = studentDAO.getRegisteredThisMonthCount();
        Map<String, Integer> genderStats = studentDAO.getGenderDistribution();
        Map<String, Integer> courseStats = studentDAO.getCourseDistribution();
        List<Student> recentStudents = studentDAO.getRecentStudents(6);
        List<Course> courses = courseDAO.getAll();

        request.setAttribute("totalStudents", totalStudents);
        request.setAttribute("totalCourses", totalCourses);
        request.setAttribute("newThisMonth", newThisMonth);
        request.setAttribute("maleCount", genderStats.getOrDefault("Male", 0));
        request.setAttribute("femaleCount", genderStats.getOrDefault("Female", 0));
        request.setAttribute("otherCount", genderStats.getOrDefault("Other", 0));
        request.setAttribute("genderStats", genderStats);
        request.setAttribute("courseStats", courseStats);
        request.setAttribute("recentStudents", recentStudents);
        request.setAttribute("courses", courses);
        request.setAttribute("dashboardLoaded", Boolean.TRUE);

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
