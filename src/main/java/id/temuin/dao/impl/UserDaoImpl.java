package id.temuin.dao.impl;

import id.temuin.dao.UserDao;
import id.temuin.util.DbConnection;
import id.temuin.util.HashUtil;
import id.temuin.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.OffsetDateTime;

public class UserDaoImpl implements UserDao {
    @Override
    public User login(String username, String plainPassword) throws Exception {
        String sql = "SELECT id, username, email, role, created_at FROM users WHERE username = ? AND password_hash = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, HashUtil.sha256Hex(plainPassword));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getLong("id"));
                    u.setUsername(rs.getString("username"));
                    u.setEmail(rs.getString("email"));
                    u.setRole(rs.getString("role"));
                    u.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
                    return u;
                }
            }
        }
        return null;
    }

    @Override
    public boolean existsByUsername(String username) throws Exception {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean existsByEmail(String email) throws Exception {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public long register(String username, String email, String passwordPlain, String role,
                         String namaLengkap, String nimAtauNip, String noTelepon, String alamat) throws Exception {
        String insertUserSql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?) RETURNING id";
        String insertProfileSql = "INSERT INTO user_profiles (user_id, nama_lengkap, nim_atau_nip, no_telepon, alamat) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = DbConnection.getConnection();
            conn.setAutoCommit(false);
            long userId;
            try (PreparedStatement ps = conn.prepareStatement(insertUserSql)) {
                ps.setString(1, username);
                ps.setString(2, email);
                ps.setString(3, HashUtil.sha256Hex(passwordPlain));
                ps.setString(4, role);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    userId = rs.getLong(1);
                }
            }
            try (PreparedStatement ps2 = conn.prepareStatement(insertProfileSql)) {
                ps2.setLong(1, userId);
                ps2.setString(2, namaLengkap);
                ps2.setString(3, nimAtauNip);
                ps2.setString(4, noTelepon);
                if (alamat == null || alamat.isBlank()) ps2.setNull(5, java.sql.Types.VARCHAR);
                else ps2.setString(5, alamat);
                ps2.executeUpdate();
            }
            conn.commit();
            return userId;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (Exception ignored) {}
            }
        }
    }
}
