package dao;

import model.BookingSession;
import model.SessionFilter;
import util.BookingException;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class SessionDAO {
    private static final String SELECT_JOIN =
            "SELECT s.*, t.full_name AS tutor_name, l.full_name AS learner_name FROM sessions s "
          + "JOIN tutors t ON s.tutor_id = t.tutor_id JOIN learners l ON s.learner_id = l.learner_id";

    private BookingSession map(ResultSet rs, boolean joined) throws SQLException {
        BookingSession s = new BookingSession();
        s.setSessionId(rs.getInt("session_id"));
        s.setTutorId(rs.getInt("tutor_id"));
        s.setLearnerId(rs.getInt("learner_id"));
        s.setSubject(rs.getString("subject"));
        s.setSessionDate(rs.getObject("session_date", LocalDate.class));
        s.setStartTime(rs.getObject("start_time", LocalTime.class));
        s.setEndTime(rs.getObject("end_time", LocalTime.class));
        s.setDuration(rs.getInt("duration"));
        s.setTotalAmount(rs.getBigDecimal("total_amount"));
        s.setSessionStatus(rs.getString("session_status"));
        s.setBookingDate(rs.getTimestamp("booking_date"));
        s.setRemarks(rs.getString("remarks"));
        if (joined) {
            s.setTutorName(rs.getString("tutor_name"));
            s.setLearnerName(rs.getString("learner_name"));
        }
        return s;
    }

    /* ------------------------------------------------------------------
     * BOOKING (transaction): lock tutor row -> check availability ->
     * check tutor overlap -> check learner overlap -> insert.
     * ------------------------------------------------------------------ */
    public int book(BookingSession s) throws SQLException, BookingException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BigDecimal rate = null;
                // Row lock serialises concurrent bookings for the same tutor, preventing double booking.
                try (PreparedStatement ps = c.prepareStatement("SELECT hourly_rate FROM tutors WHERE tutor_id=? FOR UPDATE")) {
                    ps.setInt(1, s.getTutorId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new BookingException("The selected tutor does not exist.");
                        rate = rs.getBigDecimal(1);
                    }
                }
                String day = s.getSessionDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                checkAvailability(c, s.getTutorId(), day, s.getStartTime(), s.getEndTime());
                if (overlap(c, "tutor_id", s.getTutorId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), 0))
                    throw new BookingException("This tutor already has a booking that overlaps the selected time. Please choose another slot.");
                if (overlap(c, "learner_id", s.getLearnerId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), 0))
                    throw new BookingException("You already have another session that overlaps the selected time.");

                s.setTotalAmount(rate.multiply(BigDecimal.valueOf(s.getDuration()))
                        .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
                String sql = "INSERT INTO sessions (tutor_id, learner_id, subject, session_date, start_time, end_time, duration, "
                        + "total_amount, session_status, remarks) VALUES (?,?,?,?,?,?,?,?, 'Pending', ?)";
                int id;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, s.getTutorId());
                    ps.setInt(2, s.getLearnerId());
                    ps.setString(3, s.getSubject());
                    ps.setObject(4, s.getSessionDate());
                    ps.setObject(5, s.getStartTime());
                    ps.setObject(6, s.getEndTime());
                    ps.setInt(7, s.getDuration());
                    ps.setBigDecimal(8, s.getTotalAmount());
                    ps.setString(9, s.getRemarks());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
                }
                c.commit();
                return id;
            } catch (SQLException | BookingException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private void checkAvailability(Connection c, int tutorId, String day, LocalTime start, LocalTime end)
            throws SQLException, BookingException {
        String sql = "SELECT COUNT(*) AS total, COALESCE(SUM(day_of_week=? AND start_time<=? AND end_time>=?),0) AS covered "
                   + "FROM tutor_availability WHERE tutor_id=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, day);
            ps.setObject(2, start);
            ps.setObject(3, end);
            ps.setInt(4, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt("total") == 0) throw new BookingException("This tutor has not published any available time slots yet.");
                if (rs.getInt("covered") == 0)
                    throw new BookingException("The selected time is outside the tutor's available slots on " + day + ". Please check the availability list.");
            }
        }
    }

    /** column is an internal constant (tutor_id / learner_id), never user input. */
    private boolean overlap(Connection c, String column, int id, LocalDate date, LocalTime start, LocalTime end, int excludeSessionId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM sessions WHERE " + column + "=? AND session_date=? "
                + "AND session_status IN ('Pending','Approved') AND start_time < ? AND end_time > ? AND session_id <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setObject(2, date);
            ps.setObject(3, end);
            ps.setObject(4, start);
            ps.setInt(5, excludeSessionId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    /* ------------------------------------------------------------------
     * STATUS UPDATE (transaction). tutorId / learnerId (nullable) enforce ownership;
     * allowedFrom (nullable) restricts the current status the row may be in.
     * ------------------------------------------------------------------ */
    public void updateStatus(int sessionId, Integer tutorId, Integer learnerId, String newStatus, String remarks,
                             Set<String> allowedFrom) throws SQLException, BookingException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                BookingSession s = null;
                try (PreparedStatement ps = c.prepareStatement("SELECT * FROM sessions WHERE session_id=? FOR UPDATE")) {
                    ps.setInt(1, sessionId);
                    try (ResultSet rs = ps.executeQuery()) { if (rs.next()) s = map(rs, false); }
                }
                if (s == null) throw new BookingException("Session not found.");
                if ((tutorId != null && s.getTutorId() != tutorId) || (learnerId != null && s.getLearnerId() != learnerId))
                    throw new BookingException("You are not allowed to modify this session.");
                if (allowedFrom != null && !allowedFrom.contains(s.getSessionStatus()))
                    throw new BookingException("A " + s.getSessionStatus() + " booking cannot be changed to " + newStatus + ".");
                if (learnerId != null && "Cancelled".equals(newStatus)
                        && LocalDateTime.of(s.getSessionDate(), s.getStartTime()).isBefore(LocalDateTime.now()))
                    throw new BookingException("Past sessions cannot be cancelled.");
                boolean activating = ("Pending".equals(newStatus) || "Approved".equals(newStatus)) && !newStatus.equals(s.getSessionStatus());
                if (activating && (overlap(c, "tutor_id", s.getTutorId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), sessionId)
                        || overlap(c, "learner_id", s.getLearnerId(), s.getSessionDate(), s.getStartTime(), s.getEndTime(), sessionId)))
                    throw new BookingException("This session overlaps another active booking, so it cannot be set to " + newStatus + ".");
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE sessions SET session_status=?, remarks=COALESCE(?, remarks) WHERE session_id=?")) {
                    ps.setString(1, newStatus);
                    ps.setString(2, remarks);
                    ps.setInt(3, sessionId);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | BookingException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public boolean delete(int sessionId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM sessions WHERE session_id=?")) {
            ps.setInt(1, sessionId);
            return ps.executeUpdate() > 0;
        }
    }

    public BookingSession findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_JOIN + " WHERE s.session_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs, true) : null; }
        }
    }

    public List<BookingSession> search(SessionFilter f) throws SQLException {
        StringBuilder sb = new StringBuilder(SELECT_JOIN + " WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (f.getTutorId() != null) { sb.append(" AND s.tutor_id=?"); p.add(f.getTutorId()); }
        if (f.getLearnerId() != null) { sb.append(" AND s.learner_id=?"); p.add(f.getLearnerId()); }
        if (f.getKeyword() != null && !f.getKeyword().isEmpty()) {
            sb.append(" AND (t.full_name LIKE ? OR l.full_name LIKE ? OR s.subject LIKE ?)");
            String like = "%" + f.getKeyword() + "%";
            p.add(like); p.add(like); p.add(like);
        }
        if (f.getStatus() != null && !f.getStatus().isEmpty()) { sb.append(" AND s.session_status=?"); p.add(f.getStatus()); }
        if (f.getDate() != null) { sb.append(" AND s.session_date=?"); p.add(f.getDate()); }
        if (f.isUpcomingOnly()) sb.append(" AND s.session_status='Approved' AND s.session_date >= CURDATE()");
        sb.append(f.isUpcomingOnly() ? " ORDER BY s.session_date ASC, s.start_time ASC"
                                      : " ORDER BY s.session_date DESC, s.start_time DESC");
        if (f.getLimit() != null) { sb.append(" LIMIT ?"); p.add(f.getLimit()); }
        List<BookingSession> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setObject(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs, true)); }
        }
        return list;
    }

    /** Count of sessions per status (all statuses present, zero-filled). Null ids mean "all". */
    public Map<String, Integer> statusCounts(Integer tutorId, Integer learnerId) throws SQLException {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (String st : BookingSession.STATUSES) result.put(st, 0);
        StringBuilder sb = new StringBuilder("SELECT session_status, COUNT(*) FROM sessions WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (tutorId != null) { sb.append(" AND tutor_id=?"); p.add(tutorId); }
        if (learnerId != null) { sb.append(" AND learner_id=?"); p.add(learnerId); }
        sb.append(" GROUP BY session_status");
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setObject(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) result.put(rs.getString(1), rs.getInt(2)); }
        }
        return result;
    }

    /** Approved sessions from today onwards. */
    public int countUpcoming(Integer tutorId, Integer learnerId) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT COUNT(*) FROM sessions WHERE session_status='Approved' AND session_date >= CURDATE()");
        List<Object> p = new ArrayList<>();
        if (tutorId != null) { sb.append(" AND tutor_id=?"); p.add(tutorId); }
        if (learnerId != null) { sb.append(" AND learner_id=?"); p.add(learnerId); }
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setObject(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }
}
