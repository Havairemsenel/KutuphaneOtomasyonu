import java.awt.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class UyeFrame extends JFrame {
    private JTable uyeTable;
    private JTextField txtAd, txtSoyad, txtEmail, txtTelefon, txtAra;
    private int selectedUyeId = -1;

    public UyeFrame(String userRole) { // Constructor güncellemesi
        setTitle("Üye Yönetimi (" + userRole + ")");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Üst panel: arama
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 255));
        txtAra = new JTextField(25);
        JButton btnAra = new JButton("Ara");
        btnAra.setBackground(new Color(100, 149, 237));
        btnAra.setForeground(Color.WHITE);
        btnAra.setFont(new Font("Segoe UI", Font.BOLD, 13));

        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(new JLabel("Arama:"));
        topPanel.add(txtAra);
        topPanel.add(btnAra);

        // Orta panel: tablo
        uyeTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(uyeTable);

        // Alt panel: form + butonlar
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 255));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBackground(new Color(245, 245, 255));
        txtAd = new JTextField();
        txtSoyad = new JTextField();
        txtEmail = new JTextField();
        txtTelefon = new JTextField();

        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        formPanel.add(new JLabel("Ad:"));
        formPanel.add(txtAd);
        formPanel.add(new JLabel("Soyad:"));
        formPanel.add(txtSoyad);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Telefon:"));
        formPanel.add(txtTelefon);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        buttonPanel.setBackground(new Color(245, 245, 255));
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");

        for (JButton btn : new JButton[] { btnEkle, btnGuncelle, btnSil }) {
            btn.setBackground(new Color(100, 149, 237));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            buttonPanel.add(btn);
        }

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // 🔍 Arama
        btnAra.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String keyword = "%" + txtAra.getText() + "%";
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT UyeID, Ad, Soyad, Email, Telefon, ToplamBorc FROM UYE " +
                                "WHERE Ad ILIKE ? OR Soyad ILIKE ? OR Email ILIKE ? ORDER BY UyeID ASC");
                ps.setString(1, keyword);
                ps.setString(2, keyword);
                ps.setString(3, keyword);
                setUyeTable(ps.executeQuery());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        // ➕ ÜYE EKLE (DÜZELTİLDİ)
        btnEkle.addActionListener(e -> {
            if (txtAd.getText().isBlank() ||
                    txtSoyad.getText().isBlank() ||
                    txtEmail.getText().isBlank() ||
                    txtTelefon.getText().isBlank()) {

                JOptionPane.showMessageDialog(this, "Tüm alanlar zorunludur!");
                return;
            }

            if (!Pattern.matches("^0[0-9]{10}$", txtTelefon.getText())) {
                JOptionPane.showMessageDialog(this, "Telefon formatı hatalı! Örn: 05XXXXXXXXX");
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO UYE(Ad, Soyad, Email, Telefon, ToplamBorc) VALUES(?, ?, ?, ?, 0)");
                ps.setString(1, txtAd.getText());
                ps.setString(2, txtSoyad.getText());
                ps.setString(3, txtEmail.getText());
                ps.setString(4, txtTelefon.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Üye eklendi.");
                loadUyeTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        // ✏️ ÜYE GÜNCELLE (DÜZELTİLDİ)
        btnGuncelle.addActionListener(e -> {
            if (selectedUyeId == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen güncellenecek üyeyi seçin.");
                return;
            }

            if (txtAd.getText().isBlank() ||
                    txtSoyad.getText().isBlank() ||
                    txtTelefon.getText().isBlank()) {

                JOptionPane.showMessageDialog(this, "Ad, Soyad ve Telefon boş olamaz!");
                return;
            }

            if (!Pattern.matches("^0[0-9]{10}$", txtTelefon.getText())) {
                JOptionPane.showMessageDialog(this, "Telefon formatı hatalı!");
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE UYE SET Ad=?, Soyad=?, Telefon=? WHERE UyeID=?");
                ps.setString(1, txtAd.getText());
                ps.setString(2, txtSoyad.getText());
                ps.setString(3, txtTelefon.getText());
                ps.setInt(4, selectedUyeId);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Üye güncellendi.");
                    loadUyeTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Güncelleme başarısız! Kayıt bulunamadı.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        // 🗑️ ÜYE SİL
        btnSil.addActionListener(e -> {
            if (selectedUyeId == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen silinecek üyeyi seçin.");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM UYE WHERE UyeID=?");
                ps.setInt(1, selectedUyeId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Üye silindi.");
                loadUyeTable();
            } catch (Exception ex) {
                if (ex.getMessage().contains("silinemez")) {
                    JOptionPane.showMessageDialog(this,
                            "Bu üyenin aktif ödünç kaydı veya borcu var, silinemez!");
                } else {
                    JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
                }
            }
        });

        // tablo seçimi
        uyeTable.getSelectionModel().addListSelectionListener(e -> {
            int row = uyeTable.getSelectedRow();
            if (row >= 0) {
                selectedUyeId = Integer.parseInt(uyeTable.getValueAt(row, 0).toString());
                txtAd.setText(uyeTable.getValueAt(row, 1).toString());
                txtSoyad.setText(uyeTable.getValueAt(row, 2).toString());
                txtEmail.setText(uyeTable.getValueAt(row, 3).toString());
                txtTelefon.setText(uyeTable.getValueAt(row, 4).toString());
            }
        });

        loadUyeTable();
    }

    private void loadUyeTable() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            setUyeTable(conn.prepareStatement(
                    "SELECT UyeID, Ad, Soyad, Email, Telefon, ToplamBorc FROM UYE ORDER BY UyeID ASC").executeQuery());
            temizle(); // Tablo yenilenince seçimi ve formu temizle
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void temizle() {
        txtAd.setText("");
        txtSoyad.setText("");
        txtEmail.setText("");
        txtTelefon.setText("");
        selectedUyeId = -1;
    }

    private void setUyeTable(ResultSet rs) throws Exception {
        DefaultTableModel model = new DefaultTableModel(
                new String[] { "UyeID", "Ad", "Soyad", "Email", "Telefon", "Toplam Borç" }, 0);
        while (rs.next()) {
            model.addRow(new Object[] {
                    rs.getInt("UyeID"),
                    rs.getString("Ad"),
                    rs.getString("Soyad"),
                    rs.getString("Email"),
                    rs.getString("Telefon"),
                    rs.getBigDecimal("ToplamBorc")
            });
        }
        uyeTable.setModel(model);
    }
}
