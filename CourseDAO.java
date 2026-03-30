
package dao;
import server.DBConnection;
import models.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author sinox
 */

public class CourseDAO {
    
    public boolean addCourse(Course course) {
        String sql = "INSERT INTO courses (course_id, course_name, description, capacity) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCourseId());
            stmt.setString(2, course.getCourseName());
            stmt.setString(3, course.getDescription());
            stmt.setInt(4, course.getCapacity());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in addCourse: " + e.getMessage());
            return false;
        }
    }
    
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY course_id";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Course course = new Course(
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getString("description"),
                    rs.getInt("capacity")
                );
                course.setEnrolledCount(rs.getInt("enrolled_count"));
                course.setDateCreated(rs.getTimestamp("date_created"));
                courses.add(course);
            }
        } catch (SQLException e) {
            System.err.println("Database error in getAllCourses: " + e.getMessage());
        }
        return courses;
    }
    
    public Course getCourseById(String courseId) {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Course course = new Course(
                        rs.getString("course_id"),
                        rs.getString("course_name"),
                        rs.getString("description"),
                        rs.getInt("capacity")
                    );
                    course.setEnrolledCount(rs.getInt("enrolled_count"));
                    course.setDateCreated(rs.getTimestamp("date_created"));
                    return course;
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error in getCourseById: " + e.getMessage());
        }
        return null;
    }
    
    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET course_name = ?, description = ?, capacity = ? WHERE course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCourseName());
            stmt.setString(2, course.getDescription());
            stmt.setInt(3, course.getCapacity());
            stmt.setString(4, course.getCourseId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in updateCourse: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateCourseEnrollment(String courseId, int newCount) {
        String sql = "UPDATE courses SET enrolled_count = ? WHERE course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newCount);
            stmt.setString(2, courseId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in updateCourseEnrollment: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteCourse(String courseId) {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, courseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Database error in deleteCourse: " + e.getMessage());
            return false;
        }
    }
}