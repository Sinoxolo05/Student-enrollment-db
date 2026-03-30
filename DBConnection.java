
package server;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
/**
 *
 * @author sinox
 */

public class DBConnection {
    private static final String DB_NAME = "StudentEnrolmentDB";
    private static final String URL = "jdbc:derby:" + DB_NAME + ";create=true";
    private static boolean databaseInitialized = false;
    private static final String USER = "Enrollment";
    private static final String PASSWORD = "password";
    
    static {
        initializeDriver();
    }
    
    private static void initializeDriver() {
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            System.out.println(" Derby JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println(" Failed to load Derby JDBC Driver");
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        
        if (!databaseInitialized) {
            initializeTables(conn);
            insertSampleData(conn);
            databaseInitialized = true;
        }
        
        return conn;
    }
    
    private static void initializeTables(Connection conn) {
        String[] createTables = {
            "CREATE TABLE users (" +
            "user_id VARCHAR(50) PRIMARY KEY, " +
            "password VARCHAR(100) NOT NULL, " +
            "role VARCHAR(20) NOT NULL)",
            
            "CREATE TABLE students (" +
            "student_id VARCHAR(20) PRIMARY KEY, " +
            "first_name VARCHAR(50) NOT NULL, " +
            "last_name VARCHAR(50) NOT NULL, " +
            "email VARCHAR(100) NOT NULL, " +
            "date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
            
            "CREATE TABLE courses (" +
            "course_id VARCHAR(20) PRIMARY KEY, " +
            "course_name VARCHAR(100) NOT NULL, " +
            "description VARCHAR(255), " +
            "capacity INT NOT NULL, " +
            "enrolled_count INT DEFAULT 0, " +
            "date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
            
            "CREATE TABLE enrollments (" +
            "enrollment_id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), " +
            "student_id VARCHAR(20), " +
            "course_id VARCHAR(20), " +
            "enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "UNIQUE(student_id, course_id))"
        };
        
        try (Statement stmt = conn.createStatement()) {
            for (String createTable : createTables) {
                try {
                    stmt.execute(createTable);
                    System.out.println(" Table created successfully");
                } catch (SQLException e) {
                    // Table already exists - ignore
                    if (!e.getSQLState().equals("X0Y32")) {
                        System.err.println("Table creation warning: " + e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
        }
    }
    
    private static void insertSampleData(Connection conn) {
        String[] sampleData = {
            // Admin and student users
            "INSERT INTO users VALUES ('admin', 'admin123', 'admin')",
            "INSERT INTO users VALUES ('student1', 'student123', 'student')",
            "INSERT INTO users VALUES ('student2', 'student123', 'student')",
            
            // Sample students
            "INSERT INTO students (student_id, first_name, last_name, email) VALUES ('S001', 'John', 'Doe', 'john.doe@university.edu')",
            "INSERT INTO students (student_id, first_name, last_name, email) VALUES ('S002', 'Jane', 'Smith', 'jane.smith@university.edu')",
            "INSERT INTO students (student_id, first_name, last_name, email) VALUES ('S003', 'Mike', 'Johnson', 'mike.johnson@university.edu')",
            
            // Sample courses
            "INSERT INTO courses (course_id, course_name, description, capacity) VALUES ('CS101', 'Introduction to Programming', 'Basic programming concepts and algorithms', 30)",
            "INSERT INTO courses (course_id, course_name, description, capacity) VALUES ('MATH201', 'Calculus I', 'Differential and integral calculus', 25)",
            "INSERT INTO courses (course_id, course_name, description, capacity) VALUES ('PHY101', 'Physics Fundamentals', 'Basic principles of physics and mechanics', 20)",
            "INSERT INTO courses (course_id, course_name, description, capacity) VALUES ('ENG101', 'English Composition', 'Academic writing and research methods', 35)",
            "INSERT INTO courses (course_id, course_name, description, capacity) VALUES ('BIO101', 'Biology Fundamentals', 'Introduction to cellular biology and genetics', 28)"
        };
        
        try (Statement stmt = conn.createStatement()) {
            for (String insert : sampleData) {
                try {
                    stmt.execute(insert);
                } catch (SQLException e) {
                    // Data already exists - ignore
                    if (!e.getSQLState().equals("23505")) {
                        System.err.println("Data insertion warning: " + e.getMessage());
                    }
                }
            }
            System.out.println(" Sample data inserted successfully");
        } catch (SQLException e) {
            System.err.println("Error inserting sample data: " + e.getMessage());
        }
    }
    
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println(" Database connection successful!");
        } catch (SQLException e) {
            System.err.println(" Database connection failed: " + e.getMessage());
        }
    }
    
    public static void shutdown() {
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            // Expected exception on shutdown
            if (e.getErrorCode() == 50000 && "XJ015".equals(e.getSQLState())) {
                System.out.println(" Derby database shut down normally");
            }
        }
    }
}