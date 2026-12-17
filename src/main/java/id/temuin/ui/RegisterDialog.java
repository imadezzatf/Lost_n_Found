package id.temuin.ui;

import id.temuin.dao.UserDao;
import id.temuin.dao.impl.UserDaoImpl;
import id.temuin.util.DialogHelper;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final Color primary = new Color(4, 50, 34);
    private final Color secondary = new Color(239, 224, 205);
    private final UserDao userDao = new UserDaoImpl();

    private final JTextField usernameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField namaField = new JTextField();
    private final JTextField nimField = new JTextField();
    private final JTextField telpField = new JTextField();
    private final JTextArea alamatArea = new JTextArea(3, 20);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"mahasiswa", "karyawan", "satpam"});

    public RegisterDialog(Frame owner) {
        super(owner, "Register / Daftar Akun", true);
        setSize(520, 640);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        form.setBackground(Color.WHITE);

        form.add(label("Username *"));
        form.add(fieldWrap(usernameField));
        form.add(gap());
        form.add(label("Email *"));
        form.add(fieldWrap(emailField));
        form.add(gap());
        form.add(label("Password *"));
        form.add(fieldWrap(passwordField));
        form.add(gap());
        form.add(label("Nama Lengkap *"));
        form.add(fieldWrap(namaField));
        form.add(gap());
        form.add(label("NIM/NIP *"));
        form.add(fieldWrap(nimField));
        form.add(gap());
        form.add(label("No. Telepon *"));
        form.add(fieldWrap(telpField));
        form.add(gap());
        form.add(label("Role *"));
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        form.add(roleCombo);
        form.add(gap());
        form.add(label("Alamat (opsional)"));
        alamatArea.setLineWrap(true);
        alamatArea.setWrapStyleWord(true);
        JScrollPane alamatScroll = new JScrollPane(alamatArea);
        alamatScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        form.add(alamatScroll);
        form.add(Box.createVerticalStrut(16));

        JButton daftarBtn = new JButton("Daftar");
        daftarBtn.setBackground(primary);
        daftarBtn.setForeground(Color.WHITE);
        daftarBtn.setFocusPainted(false);
        daftarBtn.addActionListener(e -> doRegister());
        JButton batalBtn = new JButton("Batal");
        batalBtn.addActionListener(e -> dispose());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(Color.WHITE);
        actions.add(batalBtn);
        actions.add(daftarBtn);

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.WHITE);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JComponent fieldWrap(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private Component gap() {
        return Box.createVerticalStrut(10);
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String nama = namaField.getText().trim();
        String nim = nimField.getText().trim();
        String telp = telpField.getText().trim();
        String role = (String) roleCombo.getSelectedItem();
        String alamat = alamatArea.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || nama.isEmpty() || nim.isEmpty() || telp.isEmpty()) {
            DialogHelper.error(this, "Semua field bertanda * wajib diisi.");
            return;
        }
        if (!email.contains("@")) {
            DialogHelper.error(this, "Format email tidak valid.");
            return;
        }
        if (password.length() < 6) {
            DialogHelper.error(this, "Password minimal 6 karakter.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Apakah data yang dimasukkan sudah benar?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (userDao.existsByUsername(username)) {
                DialogHelper.error(this, "Username sudah digunakan.");
                return;
            }
            if (userDao.existsByEmail(email)) {
                DialogHelper.error(this, "Email sudah terdaftar.");
                return;
            }
            userDao.register(username, email, password, role, nama, nim, telp, alamat.isEmpty() ? null : alamat);
            DialogHelper.info(this, "Akun berhasil dibuat, silakan login.");
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            DialogHelper.error(this, "Tidak dapat terhubung ke database");
        }
    }
}