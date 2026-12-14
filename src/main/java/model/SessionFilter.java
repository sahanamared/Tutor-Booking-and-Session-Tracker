package model;

import java.time.LocalDate;

/** Search criteria for session queries. Null / empty fields are ignored. */
public class SessionFilter {
    private Integer tutorId, learnerId, limit;
    private String keyword, status;
    private LocalDate date;
    private boolean upcomingOnly;

    public Integer getTutorId() { return tutorId; }
    public void setTutorId(Integer v) { tutorId = v; }
    public Integer getLearnerId() { return learnerId; }
    public void setLearnerId(Integer v) { learnerId = v; }
    public Integer getLimit() { return limit; }
    public void setLimit(Integer v) { limit = v; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String v) { keyword = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate v) { date = v; }
    public boolean isUpcomingOnly() { return upcomingOnly; }
    public void setUpcomingOnly(boolean v) { upcomingOnly = v; }
}
