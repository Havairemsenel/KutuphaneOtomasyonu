import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RaporFrame extends JFrame {
    private JTable table1, table2, table3;
    private JComboBox<UyeItem> cmbUye;
    private JComboBox<KatItem> cmbKategori;

    public RaporFrame() {
        setTitle("Raporlar");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Tarih Aralığına Göre Ödünç", buildOduncTarihTab());
        tabs.add("Geciken Kitaplar", buildGecikenTab());
        tabs.add("En Çok Ödünç Alınanlar", buildTopKitapTab());
        add(tabs);

        setVisible(true);
    }

    // 1. Tarih Aralığına Göre Ödünç Raporu
    private JPanel buildOduncTarihTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245, 245, 255));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filter.setBackground(new Color(245, 245, 255));
        filter.setPreferredSize(new Dimension(950, 70)); // paneli genişlet
        JTextField txtBas = new JTextField(10), txtBit = new JTextField(10);
        cmbUye = new JComboBox<>();
        cmbKategori = new JComboBox<>();
        JButton btnRun = new JButton("Raporu Çalıştır");
        btnRun.setPreferredSize(new Dimension(150, 35)); // butonun boyutunu sabitle
        styleButton(btnRun);

        filter.add(new JLabel("Başlangıç (YYYY-MM-DD):")); filter.add(txtBas);
        filter.add(new JLabel("Bitiş (YYYY-MM-DD):")); filter.add(txtBit);
        filter.add(new JLabel("Üye:")); filter.add(cmbUye);
        filter.add(new JLabel("Kategori:")); filter.add(cmbKategori);
        filter.add(btnRun);

        table1 = new JTable();
        table1.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table1.setRowHeight(22);

        p.add(filter, BorderLayout.NORTH);
        p.add(new JScrollPane(table1), BorderLayout.CENTER);

        loadUyeCombo();
        loadKategoriCombo();

        btnRun.addActionListener(e -> {
            try {
                java.sql.Date dBas = java.sql.Date.valueOf(txtBas.getText().trim());
                java.sql.Date dBit = java.sql.Date.valueOf(txtBit.getText().trim());

                try (Connection conn = DatabaseConnection.getConnection()) {
                    PreparedStatement ps = conn.prepareStatement(
                        "SELECT u.Ad || ' ' || u.Soyad AS Uye, k.Baslik, o.AlisTarihi, o.TeslimTarihi, " +
                        "CASE WHEN o.TeslimTarihi IS NULL THEN 'Aktif' ELSE 'Tamamlandı' END AS Durum " +
                        "FROM ODUNC o JOIN UYE u ON o.UyeID=u.UyeID JOIN KITAP k ON k.KitapID=o.KitapID " +
                        "WHERE o.AlisTarihi BETWEEN ? AND ? " +
                        "AND (? IS NULL OR o.UyeID = ?) " +
                        "AND (? IS NULL OR k.KategoriID = ?) " +
                        "ORDER BY o.AlisTarihi"
                    );
                    ps.setDate(1, dBas);
                    ps.setDate(2, dBit);

                    UyeItem uye = (UyeItem) cmbUye.getSelectedItem();
                    KatItem kat = (KatItem) cmbKategori.getSelectedItem();

                    if (uye == null) {
                        ps.setNull(3, java.sql.Types.INTEGER);
                        ps.setNull(4, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(3, uye.id);
                        ps.setInt(4, uye.id);
                    }

                    if (kat == null) {
                        ps.setNull(5, java.sql.Types.INTEGER);
                        ps.setNull(6, java.sql.Types.INTEGER);
                    } else {
                        ps.setInt(5, kat.id);
                        ps.setInt(6, kat.id);
                    }

                    ResultSet rs = ps.executeQuery();
                    DefaultTableModel m = new DefaultTableModel(
                        new String[]{"Üye", "Kitap", "Alış", "Teslim", "Durum"}, 0);
                    while (rs.next()) {
                        m.addRow(new Object[]{
                            rs.getString("Uye"),
                            rs.getString("Baslik"),
                            rs.getDate("AlisTarihi"),
                            rs.getDate("TeslimTarihi"),
                            rs.getString("Durum")
                        });
                    }
                    table1.setModel(m);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı yanlış veya hata: " + ex.getMessage());
            }
        });
        return p;
    }

    // 2. Geciken Kitaplar Raporu
    private JPanel buildGecikenTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245, 245, 255));

        table2 = new JTable();
        table2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table2.setRowHeight(22);

        JButton btnRun = new JButton("Gecikenleri Göster");
        styleButton(btnRun);
        btnRun.setPreferredSize(new Dimension(160, 35)); // ✅ sadece boyutu değiştirildi

        p.add(btnRun, BorderLayout.NORTH);
        p.add(new JScrollPane(table2), BorderLayout.CENTER);

        btnRun.addActionListener(e -> {
            try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                    "SELECT u.Ad || ' ' || u.Soyad AS Uye, k.Baslik, o.AlisTarihi, o.SonTeslimTarihi, " +
                    "(CURRENT_DATE - o.SonTeslimTarihi) AS GecikmeGun " + // boşluk eklendi
                    "FROM ODUNC o JOIN UYE u ON o.UyeID=u.UyeID JOIN KITAP k ON k.KitapID=o.KitapID " +
                    "WHERE o.TeslimTarihi IS NULL AND o.SonTeslimTarihi < CURRENT_DATE"
                 );
                 ResultSet rs = ps.executeQuery()) {
                DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Üye", "Kitap", "Alış", "Son Teslim", "Gecikme Gün"}, 0);
                while (rs.next()) {
                    m.addRow(new Object[]{
                    rs.getString("Uye"),
                    rs.getString("Baslik"),
                    rs.getDate("AlisTarihi"),
                    rs.getDate("SonTeslimTarihi"),
                    rs.getInt("GecikmeGun")
                });
            }
            table2.setModel(m);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });
        return p;
    }

    // 3. En Çok Ödünç Alınan Kitaplar Raporu
    private JPanel buildTopKitapTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(245, 245, 255));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filter.setBackground(new Color(245, 245, 255));
        JTextField txtBas = new JTextField(10), txtBit = new JTextField(10);
        JButton btnRun = new JButton("Raporu Çalıştır");
        styleButton(btnRun);

        filter.add(new JLabel("Başlangıç (YYYY-MM-DD):")); filter.add(txtBas);
        filter.add(new JLabel("Bitiş (YYYY-MM-DD):")); filter.add(txtBit);
        filter.add(btnRun);

        table3 = new JTable();
        table3.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table3.setRowHeight(22);

        p.add(filter, BorderLayout.NORTH);
        p.add(new JScrollPane(table3), BorderLayout.CENTER);

        btnRun.addActionListener(e -> {
            try {
                java.sql.Date dBas = java.sql.Date.valueOf(txtBas.getText().trim());
                java.sql.Date dBit = java.sql.Date.valueOf(txtBit.getText().trim());

                try (Connection conn = DatabaseConnection.getConnection()) {
                    PreparedStatement ps = conn.prepareStatement(
                        "SELECT k.Baslik, COUNT(*) AS OduncSayisi " +
                        "FROM ODUNC o JOIN KITAP k ON k.KitapID=o.KitapID " +
                        "WHERE o.AlisTarihi BETWEEN ? AND ? " +
                        "GROUP BY k.Baslik ORDER BY OduncSayisi DESC"
                    );
                    ps.setDate(1, dBas);
                    ps.setDate(2, dBit);
                    ResultSet rs = ps.executeQuery();
                    DefaultTableModel m = new DefaultTableModel(
                        new String[]{"Kitap", "Ödünç Sayısı"}, 0);
                    while (rs.next()) {
                        m.addRow(new Object[]{
                            rs.getString("Baslik"),
                            rs.getInt("OduncSayisi")
                        });
                    }
                    table3.setModel(m);
                }
            } catch (IllegalArgumentException | SQLException ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı yanlış veya hata: " + ex.getMessage());
            }
        });
        return p;
    }

    // Üye combobox doldurma
    private void loadUyeCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT UyeID, Ad || ' ' || Soyad AS AdSoyad FROM UYE ORDER BY Ad, Soyad");
             ResultSet rs = ps.executeQuery()) {
            cmbUye.removeAllItems();
            cmbUye.addItem(null); // boş seçim için
            while (rs.next()) {
                cmbUye.addItem(new UyeItem(rs.getInt("UyeID"), rs.getString("AdSoyad")));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Üye yüklenemedi: " + ex.getMessage());
        }
    }

    // Kategori combobox doldurma
    private void loadKategoriCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT KategoriID, KategoriAdi FROM KATEGORI ORDER BY KategoriAdi");
             ResultSet rs = ps.executeQuery()) {
            cmbKategori.removeAllItems();
            cmbKategori.addItem(null); // boş seçim için
            while (rs.next()) {
                cmbKategori.addItem(new KatItem(rs.getInt("KategoriID"), rs.getString("KategoriAdi")));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Kategori yüklenemedi: " + ex.getMessage());
        }
    }

    // İç sınıflar
    static class UyeItem {
        final int id; final String label;
        UyeItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    static class KatItem {
        final int id; final String label;
        KatItem(int id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }

    // Ortak buton stil metodu
    private void styleButton(JButton btn) {
        btn.setBackground(new Color(100, 149, 237));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
}