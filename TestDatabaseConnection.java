
package server;
import dao.*;
import models.*;
/**
 *
 * @author sinox
 */





public class TestDatabaseConnection {
    public static void main(String[] args) {
        System.out.println("=== Testing Student Enrollment Database ===");
        
        // Test database connection
        DBConnection.testConnection();
        
        // Test DAO operations
        testUserDAO();
        testStudentDAO();
        testCourseDAO();
        testEnrollmentDAO();
        
        System.out.println("✅ All database tests completed!");
    }
    
    private static void testUserDAO() {
        System.out.println("\n--- Testing UserDAO ---");
        UserDao userDAO = new UserDao();
        
        // Test authentication
        User user = userDAO.authenticate("admin", "admin123");
        System.out.println("Authentication test: " + (user != null ? "PASS " : "FAIL "));
        
        // Test get all users
        var users = userDAO.getAllUsers();
        System.out.println("Total users: " + users.size());
    }
    
    private static void testStudentDAO() {
        System.out.println("\n--- Testing StudentDAO ---");
        StudentDAO studentDAO = new StudentDAO();
        
        // Test get all students
        var students = studentDAO.getAllStudents();
        System.out.println("Total students: " + students.size());
        
        // Test get student by ID
        Student student = studentDAO.getStudentById("S001");
        System.out.println("Student found: " + (student != null ? student.getFirstName() : "None"));
    }
    
    private static void testCourseDAO() {
        System.out.println("\n--- Testing CourseDAO ---");
        CourseDAO courseDAO = new CourseDAO();
        
        // Test get all courses
        var courses = courseDAO.getAllCourses();
        System.out.println("Total courses: " + courses.size());
        
        for (Course course : courses) {
            System.out.println(" - " + course.getCourseId() + ": " + course.getCourseName() + 
                             " (" + course.getEnrolledCount() + "/" + course.getCapacity() + ")");
        }
    }
    
    private static void testEnrollmentDAO() {
        System.out.println("\n--- Testing EnrollmentDAO ---");
        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
        
        // Test enrollment count
        int count = enrollmentDAO.getEnrollmentCount("CS101");
        System.out.println("Enrollments in CS101: " + count);
        
        // Test if student is enrolled
        boolean enrolled = enrollmentDAO.isAlreadyEnrolled("S001", "CS101");
        System.out.println("S001 enrolled in CS101: " + enrolled);
    }
}