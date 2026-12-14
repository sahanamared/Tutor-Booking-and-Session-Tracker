package model;

import java.sql.Timestamp;

public class Learner {
    private int learnerId;
    private String fullName, email, password, phone, educationLevel, preferredSubject;
    private Timestamp createdAt;

    public int getLearnerId() { return learnerId; }
    public void setLearnerId(int v) { learnerId = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String v) { educationLevel = v; }
    public String getPreferredSubject() { return preferredSubject; }
    public void setPreferredSubject(String v) { preferredSubject = v; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp v) { createdAt = v; }
}
