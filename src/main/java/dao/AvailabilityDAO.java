package dao;

import model.Availability;
import util.BookingException;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityDAO {
    public static final List<String> DAYS =
            java.util.Arrays.asList("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");

    public List<Availability> findByTutor(int tutorId) throws SQLException {
        String sql = "SELECT availability_id, tutor_id, day_of_week, start_time, end_time FROM tutor_availability "
                + "WHERE tutor_id=? ORDER BY FIELD(day_of_week,'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday'), start_time";
        List<Availability> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tutorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Availability a = new Availability();
                    a.setAvailabilityId(rs.getInt("availability_id"));
                    a.setTutorId(rs.getInt("tutor_id"));
                    a.setDayOfWeek(rs.getString("day_of_week"));
                    a.setStartTime(rs.getObject("start_time", java.time.LocalTime.class));
                    a.setEndTime(rs.getObject("end_time", java.time.LocalTime.class));
                    list.add(a);
                }
            }
        }
        return list;
    }

    /** Adds a weekly slot; rejects slots overlapping an existing slot of the same tutor and day. */
    public void add(Availability a) throws SQLException, BookingException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM tutor_availability WHERE tutor_id=? AND day_of_week=? AND start_time < ? AND end_time > ? FOR UPDATE")) {
                    ps.setInt(1, a.getTutorId());
                    ps.setString(2, a.getDayOfWeek());
                    ps.setObject(3, a.getEndTime());
                    ps.setObject(4, a.getStartTime());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        if (rs.getInt(1) > 0) throw new BookingException("This slot overlaps with an existing slot on " + a.getDayOfWeek() + ".");
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO tutor_availability (tutor_id, day_of_week, start_time, end_time) VALUES (?,?,?,?)")) {
                    ps.setInt(1, a.getTutorId());
                    ps.setString(2, a.getDayOfWeek());
                    ps.setObject(3, a.getStartTime());
                    ps.setObject(4, a.getEndTime());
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

    public boolean delete(int availabilityId, int tutorId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tutor_availability WHERE availability_id=? AND tutor_id=?")) {
            ps.setInt(1, availabilityId);
            ps.setInt(2, tutorId);
            return ps.executeUpdate() > 0;
        }
    }
}
