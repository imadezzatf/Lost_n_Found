package id.temuin.dao.impl;

import id.temuin.dao.UserProfileDao;
import id.temuin.model.UserProfile;
import id.temuin.util.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserProfileDaoImpl implements UserProfileDao {
    @Override
    public UserProfile findProfileByUserId(long userId) throws Exception {
        String sql = "SELECT user_id, nama_lengkap, nim_atau_nip, no_telepon, alamat FROM user_profiles WHERE user_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserProfile p = new UserProfile();
                    p.setUserId(rs.getLong("user_id"));
                    p.setNamaLengkap(rs.getString("nama_lengkap"));
                    p.setNimAtauNip(rs.getString("nim_atau_nip"));
                    p.setNoTelepon(rs.getString("no_telepon"));
                    p.setAlamat(rs.getString("alamat"));
                    return p;
                }
            }
        }
        return null;
    }

    @Override
    public void createProfile(long userId, String namaLengkap, String nimAtauNip, String noTelepon, String alamat) throws Exception {
        String sql = "INSERT INTO user_profiles (user_id, nama_lengkap, nim_atau_nip, no_telepon, alamat) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, namaLengkap);
            ps.setString(3, nimAtauNip);
            ps.setString(4, noTelepon);
            if (alamat == null || alamat.isBlank()) ps.setNull(5, java.sql.Types.VARCHAR);
            else ps.setString(5, alamat);
            ps.executeUpdate();
        }
    }
}