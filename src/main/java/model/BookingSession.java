package model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BookingSession {
    public static final List<String> STATUSES =
            Collections.unmodifiableList(Arrays.asList("Pending", "Approved", "Rejected", "Completed", "Cancelled"));

    private int sessionId, tutorId, learnerId, duration;
    private String subject, sessionStatus, remarks, tutorName, learnerName;
    private LocalDate sessionDate;
    private LocalTime startTime, endTime;
    private BigDecimal totalAmount;
    private Timestamp bookingDate;

    public int getSessionId() { return sessionId; }
    public void setSessionId(int v) { sessionId = v; }
    public int getTutorId() { return tutorId; }
    public void setTutorId(int v) { tutorId = v; }
    public int getLearnerId() { return learnerId; }
    public void setLearnerId(int v) { learnerId = v; }
    public int getDuration() { return duration; }
    public void setDuration(int v) { duration = v; }
    public String getSubject() { return subject; }
    public void setSubject(String v) { subject = v; }
    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String v) { sessionStatus = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { remarks = v; }
    public String getTutorName() { return tutorName; }
    public void setTutorName(String v) { tutorName = v; }
    public String getLearnerName() { return learnerName; }
    public void setLearnerName(String v) { learnerName = v; }
    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate v) { sessionDate = v; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime v) { startTime = v; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime v) { endTime = v; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal v) { totalAmount = v; }
    public Timestamp getBookingDate() { return bookingDate; }
    public void setBookingDate(Timestamp v) { bookingDate = v; }
}
