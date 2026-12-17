package id.temuin.dao;

import id.temuin.model.UserProfile;

public interface UserProfileDao {
    UserProfile findProfileByUserId(long userId) throws Exception;
    void createProfile(long userId, String namaLengkap, String nimAtauNip, String noTelepon, String alamat) throws Exception;
}
