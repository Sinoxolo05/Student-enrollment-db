
package models;
import java.io.Serializable;
import java.sql.Timestamp;


/**
 *
 * @author sinox
 */

public class Course implements Serializable {
    private String courseId;
    private String courseName;
    private String description;
    private int capacity;
    private int enrolledCount;
    private Timestamp dateCreated;
    
    public Course() {}
    
    public Course(String courseId, String courseName, String description, int capacity) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.description = description;
        this.capacity = capacity;
        this.enrolledCount = 0;
    }
    
    // Getters and setters
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    
    public int getEnrolledCount() { return enrolledCount; }
    public void setEnrolledCount(int enrolledCount) { this.enrolledCount = enrolledCount; }
    
    public Timestamp getDateCreated() { return dateCreated; }
    public void setDateCreated(Timestamp dateCreated) { this.dateCreated = dateCreated; }
    
    public boolean isAvailable() {
        return enrolledCount < capacity;
    }
    
    @Override
    public String toString() {
        return courseId + " - " + courseName + " (" + enrolledCount + "/" + capacity + ")";
    }
}