import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private JTextField txtKullaniciAdi;
    private JPasswordField txtSifre;
    private JButton btnGiris;

    public LoginFrame() {
        setTitle("Kütüphane Giriş");
        setSize(400, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Kullanıcı Adı:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(lblUser, gbc);

        txtKullaniciAdi = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(txtKullaniciAdi, gbc);

        JLabel lblPass = new JLabel("Şifre:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(lblPass, gbc);

        txtSifre = new JPasswordField(15);
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(txtSifre, gbc);

        btnGiris = new JButton("Giriş");
        btnGiris.setBackground(new Color(70, 130, 180));
        btnGiris.setForeground(Color.WHITE);
        btnGiris.setFocusPainted(false);
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(btnGiris, gbc);

        add(panel);
        btnGiris.addActionListener(e -> girisYap());
        getRootPane().setDefaultButton(btnGiris);

        setVisible(true);
    }

    private void girisYap() {
        String kullaniciAdi = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword()).trim();

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kullanıcı adı ve şifre boş olamaz!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT KullaniciID, Rol FROM KULLANICI WHERE KullaniciAdi=? AND Sifre=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kullaniciAdi);
            ps.setString(2, sifre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int kullaniciID = rs.getInt("KullaniciID");
                String rol = rs.getString("Rol");
                JOptionPane.showMessageDialog(this, "Giriş başarılı! Rol: " + rol);

                dispose();
                new DashboardFrame(kullaniciID, kullaniciAdi, rol).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Hatalı kullanıcı adı veya şifre!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Veritabanı hatası: " + ex.getMessage());
        }
    }
}