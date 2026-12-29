package com.sms.dao;

import com.sms.model.Course;
import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Course CRUD operations.
 * Implements BaseDAO<Course> to demonstrate Interface implementation & Polymorphism.
 */
public class CourseDAO implements BaseDAO<Course> {

    @Override
    public boolean add(Course course) {
        String sql = "INSERT INTO courses (course_code, course_name, duration, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDuration());
            ps.setString(4, course.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding course: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Course course) {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, duration = ?, description = ? WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDuration());
            ps.setString(4, course.getDescription());
            ps.setInt(5, course.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating course: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting course: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Course getById(int id) {
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.duration, c.description, c.created_at, "
                   + "COUNT(s.student_id) AS student_count "
                   + "FROM courses c "
                   + "LEFT JOIN students s ON c.course_id = s.course_id "
                   + "WHERE c.course_id = ? "
                   + "GROUP BY c.course_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching course by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Course> getAll() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.duration, c.description, c.created_at, "
                   + "COUNT(s.student_id) AS student_count "
                   + "FROM courses c "
                   + "LEFT JOIN students s ON c.course_id = s.course_id "
                   + "GROUP BY c.course_id "
                   + "ORDER BY c.course_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                courses.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all courses: " + e.getMessage());
        }
        return courses;
    }

    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM courses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting courses: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Checks whether a course code already exists (optionally excluding one course ID during edit).
     */
    public boolean isCourseCodeExists(String courseCode, int excludeCourseId) {
        String sql = (excludeCourseId > 0)
            ? "SELECT COUNT(*) FROM courses WHERE course_code = ? AND course_id <> ?"
            : "SELECT COUNT(*) FROM courses WHERE course_code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, courseCode);
            if (excludeCourseId > 0) {
                ps.setInt(2, excludeCourseId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking course code: " + e.getMessage());
        }
        return false;
    }

    /**
     * Returns how many students are currently enrolled in a given course.
     * Used before deleting a course to give a clear user-friendly message.
     */
    public int getEnrolledStudentCount(int courseId) {
        String sql = "SELECT COUNT(*) FROM students WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking enrolled student count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Returns true if a course with the given ID exists.
     */
    public boolean existsById(int courseId) {
        String sql = "SELECT 1 FROM courses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error checking course existence: " + e.getMessage());
            return false;
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getInt("course_id"));
        course.setCourseCode(rs.getString("course_code"));
        course.setCourseName(rs.getString("course_name"));
        course.setDuration(rs.getString("duration"));
        course.setDescription(rs.getString("description"));
        course.setStudentCount(rs.getInt("student_count"));
        course.setCreatedAt(rs.getTimestamp("created_at"));
        return course;
    }
}
