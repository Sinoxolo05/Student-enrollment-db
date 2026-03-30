
package models;
import java.io.Serializable;
import java.sql.Timestamp;
/**
 *
 * @author sinox
 */

public class Student implements Serializable {
    private String studentId;
    private String firstName;
    private String lastName;
    private String email;
    private Timestamp dateCreated;
    
    public Student() {}
    
    public Student(String studentId, String firstName, String lastName, String email) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }
    
    // Getters and setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Timestamp getDateCreated() { return dateCreated; }
    public void setDateCreated(Timestamp dateCreated) { this.dateCreated = dateCreated; }
    
    @Override
    public String toString() {
        return studentId + " - " + firstName + " " + lastName;
    }
}