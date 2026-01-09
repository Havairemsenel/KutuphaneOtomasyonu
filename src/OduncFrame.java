import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class OduncFrame extends JFrame {
    private final int kullaniciId;
    private final JTable oduncTable;
    private final JComboBox<Item> cmbUye;
    private final JComboBox<Item> cmbKitap;
    private final JLabel lblMevcutAdet;

    public OduncFrame(int kullaniciId) {
        this.kullaniciId = kullaniciId;

        setTitle("Ödünç İşlemleri");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Üst panel
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(new Color(245, 245, 255));

        cmbUye = new JComboBox<>();
        cmbKitap = new JComboBox<>();
        lblMevcutAdet = new JLabel("Mevcut Adet: 0");

        JButton btnOduncVer = new JButton("Ödünç Ver");
        JButton btnTeslimAl = new JButton("Teslim Al (Seçili)");

        // Buton stilleri
        for (JButton btn : new JButton[]{btnOduncVer, btnTeslimAl}) {
            btn.setBackground(new Color(100, 149, 237));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        top.add(new JLabel("Üye:")); top.add(cmbUye);
        top.add(new JLabel("Kitap:")); top.add(cmbKitap);
        top.add(lblMevcutAdet);
        top.add(btnOduncVer); top.add(btnTeslimAl);

        add(top, BorderLayout.NORTH);

        // Tablo
        oduncTable = new JTable();
        oduncTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        oduncTable.setRowHeight(22);
        add(new JScrollPane(oduncTable), BorderLayout.CENTER);

        // Eventler
        btnOduncVer.addActionListener(e -> oduncVer());
        btnTeslimAl.addActionListener(e -> teslimAlSelected());
        cmbKitap.addActionListener(e -> updateMevcutAdet());
        cmbUye.addActionListener(e -> loadOduncTable()); // Seçili üyenin aktif ödünçleri

        // Comboboxları doldur
        loadUyeCombo();
        loadKitapCombo();
        loadOduncTable();

        setVisible(true);
    }

    private void loadUyeCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT UyeID, Ad || ' ' || Soyad AS AdSoyad FROM UYE ORDER BY Ad, Soyad");
             ResultSet rs = ps.executeQuery()) {
            cmbUye.removeAllItems();
            while (rs.next()) {
                cmbUye.addItem(new Item(rs.getInt("UyeID"), rs.getString("AdSoyad")));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Üye yüklenemedi: " + ex.getMessage());
        }
    }

    private void loadKitapCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT KitapID, Baslik, MevcutAdet FROM KITAP ORDER BY Baslik");
             ResultSet rs = ps.executeQuery()) {
            cmbKitap.removeAllItems();
            while (rs.next()) {
                Item item = new Item(rs.getInt("KitapID"), rs.getString("Baslik"), rs.getInt("MevcutAdet"));
                cmbKitap.addItem(item);
            }
            updateMevcutAdet();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Kitaplar yüklenemedi: " + ex.getMessage());
        }
    }

    private void updateMevcutAdet() {
        Item kitap = (Item) cmbKitap.getSelectedItem();
        if (kitap != null) {
            lblMevcutAdet.setText("Mevcut Adet: " + kitap.mevcutAdet);
        } else {
            lblMevcutAdet.setText("Mevcut Adet: 0");
        }
    }

    private void loadOduncTable() {
        Item uye = (Item) cmbUye.getSelectedItem();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT o.OduncID, u.Ad || ' ' || u.Soyad AS Uye, k.Baslik AS Kitap, " +
                    "o.AlisTarihi, o.TeslimTarihi " +
                    "FROM ODUNC o " +
                    "JOIN UYE u ON u.UyeID = o.UyeID " +
                    "JOIN KITAP k ON k.KitapID = o.KitapID ";
            if (uye != null) {
                sql += "WHERE o.UyeID=? ";
            }
            sql += "ORDER BY o.AlisTarihi DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            if (uye != null) ps.setInt(1, uye.id);

            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"OduncID", "Üye", "Kitap", "Alış Tarihi", "Teslim Tarihi"}, 0
            );
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("OduncID"),
                        rs.getString("Uye"),
                        rs.getString("Kitap"),
                        rs.getDate("AlisTarihi"),
                        rs.getDate("TeslimTarihi")
                });
            }
            oduncTable.setModel(model);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ödünç listesi yüklenemedi: " + ex.getMessage());
        }
    }

    private void oduncVer() {
        Item uye = (Item) cmbUye.getSelectedItem();
        Item kitap = (Item) cmbKitap.getSelectedItem();

        if (uye == null || kitap == null) {
            JOptionPane.showMessageDialog(this, "Üye ve kitap seçiniz.");
            return;
        }

        if (kitap.mevcutAdet <= 0) {
            JOptionPane.showMessageDialog(this, "Seçili kitapta stok yok!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (CallableStatement cs =
                         conn.prepareCall("CALL sp_yenioduncver(?, ?, ?)")) {

                cs.setInt(1, uye.id);
                cs.setInt(2, kitap.id);
                cs.setInt(3, kullaniciId);
                cs.execute();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Ödünç verildi.");
            loadKitapCombo();
            loadOduncTable();

        } catch (SQLException ex) {
            String msg = ex.getMessage().toLowerCase();
            if (msg.contains("limit")) {
                JOptionPane.showMessageDialog(this, "Üyenin ödünç limiti aşıldı!");
            } else if (msg.contains("stok")) {
                JOptionPane.showMessageDialog(this, "Kitapta yeterli stok yok!");
            } else {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    private void teslimAlSelected() {
        int row = oduncTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Teslim için bir ödünç seçiniz.");
            return;
        }
        int oduncId = (Integer) oduncTable.getValueAt(row, 0);
        try (Connection conn = DatabaseConnection.getConnection()) {
            CallableStatement cs = conn.prepareCall("CALL sp_KitapTeslimAl(?, ?)");
            cs.setInt(1, oduncId);
            cs.setDate(2, new java.sql.Date(System.currentTimeMillis()));
            cs.execute();

            // Ceza kontrolü
            PreparedStatement psCeza = conn.prepareStatement(
                    "SELECT Tutar FROM CEZA WHERE OduncID=? ORDER BY CezaID DESC LIMIT 1"
            );
            psCeza.setInt(1, oduncId);
            ResultSet rsCeza = psCeza.executeQuery();
            if (rsCeza.next()) {
                double tutar = rsCeza.getDouble("Tutar");
                JOptionPane.showMessageDialog(this,
                        "Teslim işlemi tamamlandı.\nGecikme cezası: " + tutar + " TL eklendi.");
            } else {
                JOptionPane.showMessageDialog(this, "Teslim işlemi tamamlandı, ceza yok.");
            }

            loadKitapCombo();
            loadOduncTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Teslim hatası: " + ex.getMessage());
        }
    }

    static class Item {
        final int id;
        final String label;
        final int mevcutAdet; // MevcutAdet bilgisi
        Item(int id, String label) { this(id, label, 0); }
        Item(int id, String label, int mevcutAdet) {
            this.id = id; this.label = label; this.mevcutAdet = mevcutAdet;
        }
        @Override public String toString() { return label; }
    }
}
