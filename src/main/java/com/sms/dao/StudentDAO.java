package com.sms.dao;

import com.sms.model.Student;
import com.sms.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Student CRUD, search, and dashboard statistics.
 * Implements BaseDAO<Student> using JDBC PreparedStatement for security.
 */
public class StudentDAO implements BaseDAO<Student> {

    private static final String BASE_SELECT =
        "SELECT s.student_id, s.full_name, s.roll_number, s.email, s.phone, s.gender, "
      + "s.course_id, c.course_code, c.course_name, s.address, s.registration_date "
      + "FROM students s "
      + "INNER JOIN courses c ON s.course_id = c.course_id ";

    @Override
    public boolean add(Student student) {
        String sql = "INSERT INTO students "
                   + "(full_name, roll_number, email, phone, gender, course_id, address, registration_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getFullName());
            ps.setString(2, student.getRollNumber());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getGender());
            ps.setInt(6, student.getCourseId());
            ps.setString(7, student.getAddress());
            ps.setDate(8, student.getRegistrationDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Student student) {
        String sql = "UPDATE students SET full_name = ?, roll_number = ?, email = ?, phone = ?, "
                   + "gender = ?, course_id = ?, address = ?, registration_date = ? "
                   + "WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, student.getFullName());
            ps.setString(2, student.getRollNumber());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getGender());
            ps.setInt(6, student.getCourseId());
            ps.setString(7, student.getAddress());
            ps.setDate(8, student.getRegistrationDate());
            ps.setInt(9, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Student getById(int id) {
        String sql = BASE_SELECT + "WHERE s.student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student by ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Student> getAll() {
        List<Student> students = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY s.student_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Searches students by full name or roll number (case-insensitive partial match).
     * Optionally filters by courseId when courseId > 0.
     */
    public List<Student> searchStudents(String keyword, int courseId) {
        List<Student> students = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        if (hasKeyword) {
            sql.append("AND (s.full_name LIKE ? OR s.roll_number LIKE ?) ");
        }
        if (courseId > 0) {
            sql.append("AND s.course_id = ? ");
        }
        sql.append("ORDER BY s.student_id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(index++, pattern);
                ps.setString(index++, pattern);
            }
            if (courseId > 0) {
                ps.setInt(index, courseId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        }
        return students;
    }

    /**
     * Fetches the most recently registered students for the Dashboard.
     */
    public List<Student> getRecentStudents(int limit) {
        List<Student> students = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY s.registration_date DESC, s.student_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching recent students: " + e.getMessage());
        }
        return students;
    }

    @Override
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting students: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Counts students registered within the current calendar month (live DB stat).
     */
    public int getRegisteredThisMonthCount() {
        String sql = "SELECT COUNT(*) FROM students "
                   + "WHERE YEAR(registration_date) = YEAR(CURDATE()) "
                   + "AND MONTH(registration_date) = MONTH(CURDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting monthly registrations: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Returns gender-wise student counts (Male, Female, Other) from the database.
     */
    public Map<String, Integer> getGenderDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Male", 0);
        map.put("Female", 0);
        map.put("Other", 0);

        String sql = "SELECT gender, COUNT(*) AS total FROM students GROUP BY gender";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("gender"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching gender distribution: " + e.getMessage());
        }
        return map;
    }

    /**
     * Returns student counts grouped by course name for Dashboard statistics.
     */
    public Map<String, Integer> getCourseDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT c.course_code, c.course_name, COUNT(s.student_id) AS total "
                   + "FROM courses c "
                   + "LEFT JOIN students s ON c.course_id = s.course_id "
                   + "GROUP BY c.course_id, c.course_code, c.course_name "
                   + "ORDER BY total DESC, c.course_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getString("course_code") + " - " + rs.getString("course_name"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching course distribution: " + e.getMessage());
        }
        return map;
    }

    /**
     * Prevents duplicate roll numbers when adding or editing a student.
     */
    public boolean isRollNumberExists(String rollNumber, int excludeStudentId) {
        String sql = (excludeStudentId > 0)
            ? "SELECT COUNT(*) FROM students WHERE roll_number = ? AND student_id <> ?"
            : "SELECT COUNT(*) FROM students WHERE roll_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rollNumber);
            if (excludeStudentId > 0) {
                ps.setInt(2, excludeStudentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking roll number: " + e.getMessage());
        }
        return false;
    }

    /**
     * Checks whether an email address is already registered to another student.
     */
    public boolean isEmailExists(String email, int excludeStudentId) {
        String sql = (excludeStudentId > 0)
            ? "SELECT COUNT(*) FROM students WHERE email = ? AND student_id <> ?"
            : "SELECT COUNT(*) FROM students WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            if (excludeStudentId > 0) {
                ps.setInt(2, excludeStudentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
        }
        return false;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("student_id"));
        student.setFullName(rs.getString("full_name"));
        student.setRollNumber(rs.getString("roll_number"));
        student.setEmail(rs.getString("email"));
        student.setPhone(rs.getString("phone"));
        student.setGender(rs.getString("gender"));
        student.setCourseId(rs.getInt("course_id"));
        student.setCourseCode(rs.getString("course_code"));
        student.setCourseName(rs.getString("course_name"));
        student.setAddress(rs.getString("address"));
        student.setRegistrationDate(rs.getDate("registration_date"));
        return student;
    }
}
