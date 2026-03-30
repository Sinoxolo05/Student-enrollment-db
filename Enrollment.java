
package models;
import java.io.Serializable;
import java.sql.Timestamp;

/**
 *
 * @author sinox
 */

public class Enrollment implements Serializable {
    private int enrollmentId;
    private String studentId;
    private String courseId;
    private Timestamp enrollmentDate;
    
    public Enrollment() {}
    
    public Enrollment(String studentId, String courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = new Timestamp(System.currentTimeMillis());
    }
    
    // Getters and setters
    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }
    
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    
    public Timestamp getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(Timestamp enrollmentDate) { this.enrollmentDate = enrollmentDate; }
    
    @Override
    public String toString() {
        return "Enrollment{" + enrollmentId + ", student=" + studentId + ", course=" + courseId + "}";
    }
}