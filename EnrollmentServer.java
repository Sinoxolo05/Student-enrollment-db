
package server;
import dao.*;
import models.*;
import java.io.*;
import java.net.*;
import java.util.List;
/**
 *
 * @author sinox
 */


public class EnrollmentServer {
    private static final int PORT = 8888;
    private ServerSocket serverSocket;
    private boolean running;
    
    private UserDao userDAO;
    private CourseDAO courseDAO;
    private StudentDAO studentDAO;
    private EnrollmentDAO enrollmentDAO;
    
    public EnrollmentServer() {
        this.userDAO = new UserDao();
        this.courseDAO = new CourseDAO();
        this.studentDAO = new StudentDAO();
        this.enrollmentDAO = new EnrollmentDAO();
        
        // Test database connection
        DBConnection.testConnection();
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            System.out.println("🎯 Enrollment Server started on port " + PORT);
            System.out.println("📍 Waiting for client connections...");
            
            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("🔗 Client connected: " + clientSocket.getInetAddress());
                
                // Handle client in a new thread
                new ClientHandler(clientSocket).start();
            }
            
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
    
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error stopping server: " + e.getMessage());
        }
    }
    
    private class ClientHandler extends Thread {
        private Socket clientSocket;
        private ObjectInputStream input;
        private ObjectOutputStream output;
        private User currentUser;
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }
        
        @Override
        public void run() {
            try {
                output = new ObjectOutputStream(clientSocket.getOutputStream());
                input = new ObjectInputStream(clientSocket.getInputStream());
                
                while (true) {
                    String action = (String) input.readObject();
                    System.out.println("📨 Received action: " + action);
                    
                    switch (action) {
                        case "LOGIN":
                            handleLogin();
                            break;
                        case "GET_COURSES":
                            handleGetCourses();
                            break;
                        case "GET_STUDENTS":
                            handleGetStudents();
                            break;
                        case "ADD_COURSE":
                            handleAddCourse();
                            break;
                        case "ADD_STUDENT":
                            handleAddStudent();
                            break;
                        case "ENROLL":
                            handleEnroll();
                            break;
                        case "GET_ENROLLMENTS":
                            handleGetEnrollments();
                            break;
                        case "LOGOUT":
                            handleLogout();
                            return;
                        default:
                            sendResponse("ERROR: Unknown action");
                    }
                }
                
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Client disconnected: " + e.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    System.out.println("Error closing client socket: " + e.getMessage());
                }
            }
        }
        
        private void handleLogin() throws IOException, ClassNotFoundException {
            String userId = (String) input.readObject();
            String password = (String) input.readObject();
            
            User user = userDAO.authenticate(userId, password);
            if (user != null) {
                currentUser = user;
                sendResponse("SUCCESS");
                sendResponse(user.getRole());
                System.out.println("✅ User " + userId + " logged in as " + user.getRole());
            } else {
                sendResponse("ERROR: Invalid credentials");
                System.out.println("❌ Failed login attempt for user: " + userId);
            }
        }
        
        private void handleGetCourses() throws IOException {
            List<Course> courses = courseDAO.getAllCourses();
            output.writeObject(courses);
            System.out.println("📚 Sent " + courses.size() + " courses to client");
        }
        
        private void handleGetStudents() throws IOException {
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                sendResponse("ERROR: Unauthorized access");
                return;
            }
            
            List<Student> students = studentDAO.getAllStudents();
            output.writeObject(students);
            System.out.println("👥 Sent " + students.size() + " students to admin");
        }
        
        private void handleAddCourse() throws IOException, ClassNotFoundException {
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                sendResponse("ERROR: Unauthorized access");
                return;
            }
            
            Course course = (Course) input.readObject();
            boolean success = courseDAO.addCourse(course);
            if (success) {
                sendResponse("SUCCESS: Course added successfully");
                System.out.println("✅ Admin added new course: " + course.getCourseId());
            } else {
                sendResponse("ERROR: Failed to add course");
            }
        }
        
        private void handleAddStudent() throws IOException, ClassNotFoundException {
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                sendResponse("ERROR: Unauthorized access");
                return;
            }
            
            Student student = (Student) input.readObject();
            boolean success = studentDAO.addStudent(student);
            if (success) {
                sendResponse("SUCCESS: Student added successfully");
                System.out.println("✅ Admin added new student: " + student.getStudentId());
            } else {
                sendResponse("ERROR: Failed to add student");
            }
        }
        
        private void handleEnroll() throws IOException, ClassNotFoundException {
            if (currentUser == null || !"student".equals(currentUser.getRole())) {
                sendResponse("ERROR: Unauthorized access");
                return;
            }
            
            String studentId = (String) input.readObject();
            String courseId = (String) input.readObject();
            
            // Check if student exists
            Student student = studentDAO.getStudentById(studentId);
            if (student == null) {
                sendResponse("ERROR: Student not found");
                return;
            }
            
            // Check if course exists and has capacity
            Course course = courseDAO.getCourseById(courseId);
            if (course == null) {
                sendResponse("ERROR: Course not found");
                return;
            }
            
            if (!course.isAvailable()) {
                sendResponse("ERROR: Course is full");
                return;
            }
            
            // Check if already enrolled
            if (enrollmentDAO.isAlreadyEnrolled(studentId, courseId)) {
                sendResponse("ERROR: Already enrolled in this course");
                return;
            }
            
            // Create enrollment
            Enrollment enrollment = new Enrollment(studentId, courseId);
            boolean success = enrollmentDAO.addEnrollment(enrollment);
            
            if (success) {
                // Update course enrollment count
                int newCount = enrollmentDAO.getEnrollmentCount(courseId);
                courseDAO.updateCourseEnrollment(courseId, newCount);
                sendResponse("SUCCESS: Enrollment successful");
                System.out.println("✅ Student " + studentId + " enrolled in " + courseId);
            } else {
                sendResponse("ERROR: Failed to enroll");
            }
        }
        
        private void handleGetEnrollments() throws IOException, ClassNotFoundException {
            if (currentUser == null) {
                sendResponse("ERROR: Not authenticated");
                return;
            }
            
            String studentId = (String) input.readObject();
            List<Enrollment> enrollments = enrollmentDAO.getEnrollmentsByStudent(studentId);
            output.writeObject(enrollments);
            System.out.println("📋 Sent " + enrollments.size() + " enrollments for student " + studentId);
        }
        
        private void handleLogout() throws IOException {
            if (currentUser != null) {
                System.out.println("👋 User " + currentUser.getUserId() + " logged out");
            }
            currentUser = null;
            sendResponse("SUCCESS: Logged out");
        }
        
        private void sendResponse(String message) throws IOException {
            output.writeObject(message);
            output.flush();
        }
    }
    
    public static void main(String[] args) {
        EnrollmentServer server = new EnrollmentServer();
        server.start();
    }
}