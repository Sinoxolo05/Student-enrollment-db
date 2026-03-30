
package dao;
import server.DBConnection;
import models.Enrollment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author sinox
 */

public class EnrollmentDAO {
    
    public boolean addEnrollment(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, enrollment.getStudentId());
            stmt.setString(2, enrollment.getCourseId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in addEnrollment: " + e.getMessage());
            return false;
        }
    }
    
    public List<Enrollment> getEnrollmentsByStudent(String studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE student_id = ? ORDER BY enrollment_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Enrollment enrollment = new Enrollment(
                        rs.getString("student_id"),
                        rs.getString("course_id")
                    );
                    enrollment.setEnrollmentId(rs.getInt("enrollment_id"));
                    enrollment.setEnrollmentDate(rs.getTimestamp("enrollment_date"));
                    enrollments.add(enrollment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error in getEnrollmentsByStudent: " + e.getMessage());
        }
        return enrollments;
    }
    
    public List<Enrollment> getEnrollmentsByCourse(String courseId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT * FROM enrollments WHERE course_id = ? ORDER BY enrollment_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Enrollment enrollment = new Enrollment(
                        rs.getString("student_id"),
                        rs.getString("course_id")
                    );
                    enrollment.setEnrollmentId(rs.getInt("enrollment_id"));
                    enrollment.setEnrollmentDate(rs.getTimestamp("enrollment_date"));
                    enrollments.add(enrollment);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error in getEnrollmentsByCourse: " + e.getMessage());
        }
        return enrollments;
    }
    
    public boolean isAlreadyEnrolled(String studentId, String courseId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error in isAlreadyEnrolled: " + e.getMessage());
        }
        return false;
    }
    
    public int getEnrollmentCount(String courseId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error in getEnrollmentCount: " + e.getMessage());
        }
        return 0;
    }
    
    public boolean deleteEnrollment(int enrollmentId) {
        String sql = "DELETE FROM enrollments WHERE enrollment_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in deleteEnrollment: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteEnrollment(String studentId, String courseId) {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, studentId);
            stmt.setString(2, courseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in deleteEnrollment: " + e.getMessage());
            return false;
        }
    }
}