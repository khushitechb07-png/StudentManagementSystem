package com.sms.controller;

import com.sms.dao.CourseDAO;
import com.sms.model.Course;
import com.sms.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Controller Servlet handling all Course CRUD operations.
 * URL Mapping: /courses
 *
 * Supported GET actions:
 * - list (default): displays all courses in courses.jsp
 * - new           : opens add-course.jsp in create mode
 * - edit          : opens add-course.jsp in edit mode (?id=)
 *
 * Supported POST actions:
 * - add           : validates and creates a new course
 * - update        : validates and updates an existing course
 * - delete        : deletes a course (only if no students are enrolled)
 */
@WebServlet("/courses")
public class CourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private CourseDAO courseDAO;

    @Override
    public void init() {
        courseDAO = new CourseDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = ValidationUtil.trim(request.getParameter("action"));
        if (action.isEmpty()) {
            action = "list";
        }

        switch (action) {
            case "new":
                showCourseForm(request, response, null);
                break;
            case "edit":
                showEditCourseForm(request, response);
                break;
            case "list":
            default:
                listCourses(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = ValidationUtil.trim(request.getParameter("action"));

        switch (action) {
            case "add":
                addCourse(request, response);
                break;
            case "update":
                updateCourse(request, response);
                break;
            case "delete":
                deleteCourse(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/courses?action=list");
                break;
        }
    }

    private void listCourses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Course> courses = courseDAO.getAll();
        request.setAttribute("courses", courses);
        request.setAttribute("coursesLoaded", Boolean.TRUE);
        transferFlashMessages(request);
        request.getRequestDispatcher("/courses.jsp").forward(request, response);
    }

    private void showCourseForm(HttpServletRequest request, HttpServletResponse response, Course course)
            throws ServletException, IOException {
        if (course != null) {
            request.setAttribute("course", course);
            request.setAttribute("editMode", Boolean.TRUE);
        }
        request.setAttribute("courseFormLoaded", Boolean.TRUE);
        request.getRequestDispatcher("/add-course.jsp").forward(request, response);
    }

    private void showEditCourseForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid course ID.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        Course course = courseDAO.getById(id);
        if (course == null) {
            setFlashError(request, "Course not found.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        showCourseForm(request, response, course);
    }

    private void addCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Course course = buildCourseFromRequest(request);
        String error = validateCourse(course, 0);

        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("course", course);
            request.setAttribute("courseFormLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-course.jsp").forward(request, response);
            return;
        }

        if (courseDAO.add(course)) {
            setFlashSuccess(request, "Course \"" + course.getCourseName() + "\" (" + course.getCourseCode() + ") added successfully.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
        } else {
            request.setAttribute("errorMessage", "Failed to add course. Please try again.");
            request.setAttribute("course", course);
            request.setAttribute("courseFormLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-course.jsp").forward(request, response);
        }
    }

    private void updateCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid course ID.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        Course course = buildCourseFromRequest(request);
        course.setId(id);

        String error = validateCourse(course, id);
        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("course", course);
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("courseFormLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-course.jsp").forward(request, response);
            return;
        }

        if (courseDAO.update(course)) {
            setFlashSuccess(request, "Course \"" + course.getCourseName() + "\" updated successfully.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
        } else {
            request.setAttribute("errorMessage", "Failed to update course. Please try again.");
            request.setAttribute("course", course);
            request.setAttribute("editMode", Boolean.TRUE);
            request.setAttribute("courseFormLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-course.jsp").forward(request, response);
        }
    }

    private void deleteCourse(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid course ID.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        Course existing = courseDAO.getById(id);
        if (existing == null) {
            setFlashError(request, "Course no longer exists.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        int enrolled = courseDAO.getEnrolledStudentCount(id);
        if (enrolled > 0) {
            setFlashError(request,
                "Cannot delete \"" + existing.getCourseName() + "\" because " + enrolled
                + " student(s) are currently enrolled in it. Please reassign or remove those students first.");
            response.sendRedirect(request.getContextPath() + "/courses?action=list");
            return;
        }

        if (courseDAO.delete(id)) {
            setFlashSuccess(request, "Course \"" + existing.getCourseName() + "\" deleted successfully.");
        } else {
            setFlashError(request, "Failed to delete course. Please try again.");
        }
        response.sendRedirect(request.getContextPath() + "/courses?action=list");
    }

    private Course buildCourseFromRequest(HttpServletRequest request) {
        Course course = new Course();
        course.setCourseCode(ValidationUtil.trim(request.getParameter("courseCode")).toUpperCase());
        course.setCourseName(ValidationUtil.trim(request.getParameter("courseName")));
        course.setDuration(ValidationUtil.trim(request.getParameter("duration")));
        course.setDescription(ValidationUtil.trim(request.getParameter("description")));
        return course;
    }

    private String validateCourse(Course course, int excludeCourseId) {
        if (!ValidationUtil.isValidCourseCode(course.getCourseCode())) {
            return "Course Code must be 2 to 20 characters (letters, numbers, hyphens, or underscores).";
        }
        if (courseDAO.isCourseCodeExists(course.getCourseCode(), excludeCourseId)) {
            return "Course Code \"" + course.getCourseCode() + "\" already exists.";
        }
        if (ValidationUtil.isBlank(course.getCourseName()) || course.getCourseName().length() < 2) {
            return "Course Name is required and must be at least 2 characters.";
        }
        if (course.getCourseName().length() > 100) {
            return "Course Name must not exceed 100 characters.";
        }
        if (ValidationUtil.isBlank(course.getDuration())) {
            return "Course Duration is required (e.g., 3 Years or 4 Years).";
        }
        if (course.getDuration().length() > 40) {
            return "Course Duration must not exceed 40 characters.";
        }
        if (course.getDescription() != null && course.getDescription().length() > 300) {
            return "Description must not exceed 300 characters.";
        }
        return null;
    }

    private void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession().setAttribute("flashSuccess", message);
    }

    private void setFlashError(HttpServletRequest request, String message) {
        request.getSession().setAttribute("flashError", message);
    }

    private void transferFlashMessages(HttpServletRequest request) {
        Object success = request.getSession().getAttribute("flashSuccess");
        if (success != null) {
            request.setAttribute("successMessage", success);
            request.getSession().removeAttribute("flashSuccess");
        }
        Object error = request.getSession().getAttribute("flashError");
        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.getSession().removeAttribute("flashError");
        }
    }
}
