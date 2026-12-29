package com.sms.controller;

import com.sms.dao.CourseDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller Servlet handling all Student CRUD, View Details, and Search actions.
 * URL Mapping: /students
 *
 * Supported GET actions:
 * - list (default): displays all students (supports optional ?keyword= and ?courseId=)
 * - new           : opens add-student.jsp with course dropdown
 * - edit          : opens edit-student.jsp populated with student data (?id=)
 * - view          : opens student-details.jsp (?id=)
 *
 * Supported POST actions:
 * - add           : validates & inserts a new student
 * - update        : validates & updates an existing student
 * - delete        : deletes a student by ID
 */
@WebServlet("/students")
public class StudentServlet extends HttpServlet {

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

        String action = ValidationUtil.trim(request.getParameter("action"));
        if (action.isEmpty()) {
            action = "list";
        }

        switch (action) {
            case "new":
                showAddForm(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "view":
                showStudentDetails(request, response);
                break;
            case "search":
            case "list":
            default:
                listStudents(request, response);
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
                addStudent(request, response);
                break;
            case "update":
                updateStudent(request, response);
                break;
            case "delete":
                deleteStudent(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/students?action=list");
                break;
        }
    }

    private void listStudents(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = ValidationUtil.trim(request.getParameter("keyword"));
        int courseId = ValidationUtil.parsePositiveInt(request.getParameter("courseId"));

        List<Student> students;
        if (!keyword.isEmpty() || courseId > 0) {
            students = studentDAO.searchStudents(keyword, courseId);
        } else {
            students = studentDAO.getAll();
        }

        List<Course> courses = courseDAO.getAll();

        request.setAttribute("students", students);
        request.setAttribute("courses", courses);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedCourseId", courseId);
        request.setAttribute("totalMatching", students.size());
        request.setAttribute("studentsLoaded", Boolean.TRUE);

        // Move flash messages from session to request if present
        transferFlashMessages(request);

        request.getRequestDispatcher("/view-students.jsp").forward(request, response);
    }

    private void showAddForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("courses", courseDAO.getAll());
        request.setAttribute("todayDate", LocalDate.now().toString());
        request.setAttribute("formLoaded", Boolean.TRUE);
        request.getRequestDispatcher("/add-student.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid student ID provided.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        Student student = studentDAO.getById(id);
        if (student == null) {
            setFlashError(request, "Student record not found.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        request.setAttribute("student", student);
        request.setAttribute("courses", courseDAO.getAll());
        request.setAttribute("formLoaded", Boolean.TRUE);
        request.getRequestDispatcher("/edit-student.jsp").forward(request, response);
    }

    private void showStudentDetails(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid student ID provided.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        Student student = studentDAO.getById(id);
        if (student == null) {
            setFlashError(request, "Student record not found.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        transferFlashMessages(request);
        request.setAttribute("student", student);
        request.setAttribute("detailsLoaded", Boolean.TRUE);
        request.getRequestDispatcher("/student-details.jsp").forward(request, response);
    }

    private void addStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Student student = buildStudentFromRequest(request);
        String error = validateStudent(student, 0);

        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("student", student);
            request.setAttribute("courses", courseDAO.getAll());
            request.setAttribute("todayDate",
                student.getRegistrationDate() != null ? student.getRegistrationDate().toString() : LocalDate.now().toString());
            request.setAttribute("formLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-student.jsp").forward(request, response);
            return;
        }

        if (studentDAO.add(student)) {
            setFlashSuccess(request, "Student \"" + student.getFullName() + "\" (" + student.getRollNumber() + ") added successfully.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
        } else {
            request.setAttribute("errorMessage", "Failed to save student record. Please try again.");
            request.setAttribute("student", student);
            request.setAttribute("courses", courseDAO.getAll());
            request.setAttribute("todayDate",
                student.getRegistrationDate() != null ? student.getRegistrationDate().toString() : LocalDate.now().toString());
            request.setAttribute("formLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/add-student.jsp").forward(request, response);
        }
    }

    private void updateStudent(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid student ID provided.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        Student student = buildStudentFromRequest(request);
        student.setId(id);

        String error = validateStudent(student, id);
        if (error != null) {
            request.setAttribute("errorMessage", error);
            request.setAttribute("student", student);
            request.setAttribute("courses", courseDAO.getAll());
            request.setAttribute("formLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/edit-student.jsp").forward(request, response);
            return;
        }

        if (studentDAO.update(student)) {
            setFlashSuccess(request, "Student \"" + student.getFullName() + "\" updated successfully.");
            response.sendRedirect(request.getContextPath() + "/students?action=view&id=" + id);
        } else {
            request.setAttribute("errorMessage", "Failed to update student record. Please try again.");
            request.setAttribute("student", student);
            request.setAttribute("courses", courseDAO.getAll());
            request.setAttribute("formLoaded", Boolean.TRUE);
            request.getRequestDispatcher("/edit-student.jsp").forward(request, response);
        }
    }

    private void deleteStudent(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = ValidationUtil.parsePositiveInt(request.getParameter("id"));
        if (id == -1) {
            setFlashError(request, "Invalid student ID.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        Student existing = studentDAO.getById(id);
        if (existing == null) {
            setFlashError(request, "Student record no longer exists.");
            response.sendRedirect(request.getContextPath() + "/students?action=list");
            return;
        }

        if (studentDAO.delete(id)) {
            setFlashSuccess(request, "Student \"" + existing.getFullName() + "\" (" + existing.getRollNumber() + ") deleted successfully.");
        } else {
            setFlashError(request, "Unable to delete student record. Please try again.");
        }
        response.sendRedirect(request.getContextPath() + "/students?action=list");
    }

    private Student buildStudentFromRequest(HttpServletRequest request) {
        Student student = new Student();
        student.setFullName(ValidationUtil.trim(request.getParameter("fullName")));
        student.setRollNumber(ValidationUtil.trim(request.getParameter("rollNumber")).toUpperCase());
        student.setEmail(ValidationUtil.trim(request.getParameter("email")).toLowerCase());
        student.setPhone(ValidationUtil.normalizePhone(request.getParameter("phone")));
        student.setGender(ValidationUtil.trim(request.getParameter("gender")));
        student.setCourseId(ValidationUtil.parsePositiveInt(request.getParameter("courseId")));
        student.setAddress(ValidationUtil.trim(request.getParameter("address")));

        String dateStr = ValidationUtil.trim(request.getParameter("registrationDate"));
        if (!dateStr.isEmpty()) {
            try {
                student.setRegistrationDate(Date.valueOf(dateStr));
            } catch (IllegalArgumentException e) {
                student.setRegistrationDate(null);
            }
        } else {
            student.setRegistrationDate(Date.valueOf(LocalDate.now()));
        }
        return student;
    }

    private String validateStudent(Student student, int excludeStudentId) {
        if (ValidationUtil.isBlank(student.getFullName()) || student.getFullName().length() < 2) {
            return "Full Name is required and must be at least 2 characters.";
        }
        if (student.getFullName().length() > 100) {
            return "Full Name must not exceed 100 characters.";
        }
        if (!ValidationUtil.isValidRollNumber(student.getRollNumber())) {
            return "Roll Number must be 3 to 20 characters (letters, numbers, hyphens, or underscores only).";
        }
        if (studentDAO.isRollNumberExists(student.getRollNumber(), excludeStudentId)) {
            return "Roll Number \"" + student.getRollNumber() + "\" is already assigned to another student.";
        }
        if (!ValidationUtil.isValidEmail(student.getEmail())) {
            return "Please enter a valid email address.";
        }
        if (studentDAO.isEmailExists(student.getEmail(), excludeStudentId)) {
            return "Email \"" + student.getEmail() + "\" is already registered to another student.";
        }
        if (!ValidationUtil.isValidPhone(student.getPhone())) {
            return "Phone Number must contain 10 to 15 digits.";
        }
        if (!ValidationUtil.isValidGender(student.getGender())) {
            return "Please select a valid gender.";
        }
        if (student.getCourseId() <= 0 || !courseDAO.existsById(student.getCourseId())) {
            return "Please select a valid course.";
        }
        if (ValidationUtil.isBlank(student.getAddress()) || student.getAddress().length() < 5) {
            return "Address is required and must be at least 5 characters.";
        }
        if (student.getAddress().length() > 255) {
            return "Address must not exceed 255 characters.";
        }
        if (student.getRegistrationDate() == null) {
            return "Please enter a valid registration date (YYYY-MM-DD).";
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
