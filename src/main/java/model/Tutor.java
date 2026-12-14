package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Tutor {
    private int tutorId;
    private int experienceYears;
    private String fullName, email, password, phone, qualification, specialization, bio, availability;
    private BigDecimal hourlyRate;
    private Timestamp createdAt;

    public int getTutorId() { return tutorId; }
    public void setTutorId(int v) { tutorId = v; }
    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int v) { experienceYears = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getQualification() { return qualification; }
    public void setQualification(String v) { qualification = v; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String v) { specialization = v; }
    public String getBio() { return bio; }
    public void setBio(String v) { bio = v; }
    public String getAvailability() { return availability; }
    public void setAvailability(String v) { availability = v; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal v) { hourlyRate = v; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp v) { createdAt = v; }
}
