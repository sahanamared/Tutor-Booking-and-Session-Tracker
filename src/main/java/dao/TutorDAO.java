package dao;

import model.Tutor;
import util.DatabaseConnection;
import util.FormHelper;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class TutorDAO {
    private static final String COLS = "tutor_id, full_name, email, password, phone, qualification, specialization, "
            + "experience_years, hourly_rate, bio, availability, created_at";

    private Tutor map(ResultSet rs) throws SQLException {
        Tutor t = new Tutor();
        t.setTutorId(rs.getInt("tutor_id"));
        t.setFullName(rs.getString("full_name"));
        t.setEmail(rs.getString("email"));
        t.setPassword(rs.getString("password"));
        t.setPhone(rs.getString("phone"));
        t.setQualification(rs.getString("qualification"));
        t.setSpecialization(rs.getString("specialization"));
        t.setExperienceYears(rs.getInt("experience_years"));
        t.setHourlyRate(rs.getBigDecimal("hourly_rate"));
        t.setBio(rs.getString("bio"));
        t.setAvailability(rs.getString("availability"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }

    public int add(Tutor t) throws SQLException {
        String sql = "INSERT INTO tutors (full_name, email, password, phone, qualification, specialization, "
                + "experience_years, hourly_rate, bio, availability) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getFullName());
            ps.setString(2, t.getEmail());
            ps.setString(3, t.getPassword());
            ps.setString(4, t.getPhone());
            ps.setString(5, t.getQualification());
            ps.setString(6, t.getSpecialization());
            ps.setInt(7, t.getExperienceYears());
            ps.setBigDecimal(8, t.getHourlyRate());
            ps.setString(9, t.getBio());
            ps.setString(10, t.getAvailability());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
        }
    }

    /** Updates everything except the password. */
    public boolean update(Tutor t) throws SQLException {
        String sql = "UPDATE tutors SET full_name=?, email=?, phone=?, qualification=?, specialization=?, "
                + "experience_years=?, hourly_rate=?, bio=?, availability=? WHERE tutor_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, t.getFullName());
            ps.setString(2, t.getEmail());
            ps.setString(3, t.getPhone());
            ps.setString(4, t.getQualification());
            ps.setString(5, t.getSpecialization());
            ps.setInt(6, t.getExperienceYears());
            ps.setBigDecimal(7, t.getHourlyRate());
            ps.setString(8, t.getBio());
            ps.setString(9, t.getAvailability());
            ps.setInt(10, t.getTutorId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int id, String hash) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE tutors SET password=? WHERE tutor_id=?")) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tutors WHERE tutor_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Tutor findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM tutors WHERE tutor_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public Tutor findByEmail(String email) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM tutors WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public boolean emailExists(String email, int excludeId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM tutors WHERE email=? AND tutor_id<>?")) {
            ps.setString(1, email);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    /** Dynamic search: name/qualification/subject keyword, subject, minimum experience, maximum hourly rate. */
    public List<Tutor> search(String q, String subject, Integer minExp, BigDecimal maxRate) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT " + COLS + " FROM tutors WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (q != null && !q.isEmpty()) {
            sb.append(" AND (full_name LIKE ? OR specialization LIKE ? OR qualification LIKE ?)");
            String like = "%" + q + "%";
            p.add(like); p.add(like); p.add(like);
        }
        if (subject != null && !subject.isEmpty()) { sb.append(" AND specialization LIKE ?"); p.add("%" + subject + "%"); }
        if (minExp != null) { sb.append(" AND experience_years >= ?"); p.add(minExp); }
        if (maxRate != null) { sb.append(" AND hourly_rate <= ?"); p.add(maxRate); }
        sb.append(" ORDER BY full_name");
        List<Tutor> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setObject(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }

    /** All distinct subjects taught (for dropdown filters). */
    public List<String> allSubjects() throws SQLException {
        Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT specialization FROM tutors");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) set.addAll(FormHelper.splitSubjects(rs.getString(1)));
        }
        return new ArrayList<>(set);
    }

    public int count() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM tutors");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
