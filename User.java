
package models;
import java.io.Serializable;
/**
 *
 * @author sinox
 */

import java.io.Serializable;

public class User implements Serializable {
    private String userId;
    private String password;
    private String role;
    
    public User() {}
    
    public User(String userId, String password, String role) {
        this.userId = userId;
        this.password = password;
        this.role = role;
    }
    
    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    @Override
    public String toString() {
        return "User{userId='" + userId + "', role='" + role + "'}";
    }
}