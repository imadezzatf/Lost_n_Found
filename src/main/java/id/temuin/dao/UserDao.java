package id.temuin.dao;

import id.temuin.model.User;

public interface UserDao {
    User login(String username, String plainPassword) throws Exception;
    boolean existsByUsername(String username) throws Exception;
    boolean existsByEmail(String email) throws Exception;
    long register(String username, String email, String passwordPlain, String role,
                  String namaLengkap, String nimAtauNip, String noTelepon, String alamat) throws Exception;
}
