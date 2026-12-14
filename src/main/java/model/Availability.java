package model;

import java.time.LocalTime;

public class Availability {
    private int availabilityId, tutorId;
    private String dayOfWeek;
    private LocalTime startTime, endTime;

    public int getAvailabilityId() { return availabilityId; }
    public void setAvailabilityId(int v) { availabilityId = v; }
    public int getTutorId() { return tutorId; }
    public void setTutorId(int v) { tutorId = v; }
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String v) { dayOfWeek = v; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime v) { startTime = v; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime v) { endTime = v; }
}
