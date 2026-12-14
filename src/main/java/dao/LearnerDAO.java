package dao;

import model.Learner;
import util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LearnerDAO {
    private static final String COLS = "learner_id, full_name, email, password, phone, education_level, preferred_subject, created_at";

    private Learner map(ResultSet rs) throws SQLException {
        Learner l = new Learner();
        l.setLearnerId(rs.getInt("learner_id"));
        l.setFullName(rs.getString("full_name"));
        l.setEmail(rs.getString("email"));
        l.setPassword(rs.getString("password"));
        l.setPhone(rs.getString("phone"));
        l.setEducationLevel(rs.getString("education_level"));
        l.setPreferredSubject(rs.getString("preferred_subject"));
        l.setCreatedAt(rs.getTimestamp("created_at"));
        return l;
    }

    public int add(Learner l) throws SQLException {
        String sql = "INSERT INTO learners (full_name, email, password, phone, education_level, preferred_subject) VALUES (?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getFullName());
            ps.setString(2, l.getEmail());
            ps.setString(3, l.getPassword());
            ps.setString(4, l.getPhone());
            ps.setString(5, l.getEducationLevel());
            ps.setString(6, l.getPreferredSubject());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
        }
    }

    public boolean update(Learner l) throws SQLException {
        String sql = "UPDATE learners SET full_name=?, email=?, phone=?, education_level=?, preferred_subject=? WHERE learner_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getFullName());
            ps.setString(2, l.getEmail());
            ps.setString(3, l.getPhone());
            ps.setString(4, l.getEducationLevel());
            ps.setString(5, l.getPreferredSubject());
            ps.setInt(6, l.getLearnerId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int id, String hash) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE learners SET password=? WHERE learner_id=?")) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM learners WHERE learner_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Learner findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM learners WHERE learner_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public Learner findByEmail(String email) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLS + " FROM learners WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    public boolean emailExists(String email, int excludeId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM learners WHERE email=? AND learner_id<>?")) {
            ps.setString(1, email);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        }
    }

    public List<Learner> search(String q) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT " + COLS + " FROM learners WHERE 1=1");
        List<String> p = new ArrayList<>();
        if (q != null && !q.isEmpty()) {
            sb.append(" AND (full_name LIKE ? OR email LIKE ? OR phone LIKE ? OR preferred_subject LIKE ?)");
            String like = "%" + q + "%";
            for (int i = 0; i < 4; i++) p.add(like);
        }
        sb.append(" ORDER BY full_name");
        List<Learner> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setString(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        }
        return list;
    }

    public int count() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM learners");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
