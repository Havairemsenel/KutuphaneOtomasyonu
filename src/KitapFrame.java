import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KitapFrame extends JFrame {
    // ---------- Kitap Alanları ----------
    private JTable kitapTable;
    private JTextField txtBaslik, txtYazar, txtYayinevi, txtBasimYili, txtToplamAdet, txtAra;
    private JButton btnKategoriSec;
    private int selectedKitapId = -1;

    // Seçilen kategori
    private int secilenKategoriId = -1;
    private String secilenKategoriAdi = "";

    public KitapFrame(String userRole) { // Constructor güncellemesi
        setTitle("Kitap Yönetimi (" + userRole + ")");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ----------------- ÜST PANEL: Arama -----------------
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(245, 245, 255));
        txtAra = new JTextField(20);
        JButton btnAra = new JButton("Ara");
        styleButton(btnAra);
        topPanel.add(new JLabel("Arama:"));
        topPanel.add(txtAra);
        topPanel.add(btnAra);

        // ----------------- TABLO -----------------
        kitapTable = new JTable();
        kitapTable.setRowHeight(22);
        JScrollPane scrollPane = new JScrollPane(kitapTable);

        // ----------------- ALT PANEL: Form + Buton -----------------
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 245, 255));

        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        formPanel.setBackground(new Color(245, 245, 255));

        txtBaslik = new JTextField();
        txtYazar = new JTextField();
        txtYayinevi = new JTextField();
        txtBasimYili = new JTextField();
        txtToplamAdet = new JTextField();
        btnKategoriSec = new JButton("Kategori Seç");
        styleButton(btnKategoriSec);
        JButton btnKategoriYonet = new JButton("Kategori Yönetimi");
        styleButton(btnKategoriYonet);

        formPanel.add(new JLabel("Başlık:"));
        formPanel.add(txtBaslik);
        formPanel.add(new JLabel("Yazar:"));
        formPanel.add(txtYazar);
        formPanel.add(new JLabel("Yayınevi:"));
        formPanel.add(txtYayinevi);
        formPanel.add(new JLabel("Basım Yılı:"));
        formPanel.add(txtBasimYili);
        formPanel.add(new JLabel("Toplam Adet:"));
        formPanel.add(txtToplamAdet);
        formPanel.add(new JLabel("Kategori:"));
        formPanel.add(btnKategoriSec);
        formPanel.add(new JLabel(""));
        formPanel.add(btnKategoriYonet);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        buttonPanel.setBackground(new Color(245, 245, 255));

        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
        styleButton(btnEkle);
        styleButton(btnGuncelle);
        styleButton(btnSil);

        buttonPanel.add(btnEkle);
        buttonPanel.add(btnGuncelle);
        buttonPanel.add(btnSil);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        // ----------------- FRAME'E EKLE -----------------
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // ----------------- VERİLERİ YÜKLE -----------------
        loadKitapTable();

        // ----------------- BUTON ACTION -----------------
        btnAra.addActionListener(e -> ara());
        btnEkle.addActionListener(e -> ekle());
        btnGuncelle.addActionListener(e -> guncelle());
        btnSil.addActionListener(e -> sil());

        // Kategori seçimi
        btnKategoriSec.addActionListener(e -> {
            KategoriSecFrame ks = new KategoriSecFrame();
            ks.setVisible(true);
        });

        // Kategori yönetimi
        btnKategoriYonet.addActionListener(e -> {
            KategoriFrame kf = new KategoriFrame();
            kf.setVisible(true);
        });

        // ----------------- TABLO SEÇİM -----------------
        kitapTable.getSelectionModel().addListSelectionListener(e -> tabloSecim());

        setVisible(true);
    }

    // ----------------- ARAMA -----------------
    private void ara() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String key = "%" + txtAra.getText().trim() + "%";
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT k.KitapID, k.Baslik, k.Yazar, k.Yayinevi, k.BasimYili, k.KategoriID, kat.KategoriAdi, k.ToplamAdet, k.MevcutAdet "
                            +
                            "FROM KITAP k JOIN KATEGORI kat ON k.KategoriID = kat.KategoriID " +
                            "WHERE k.Baslik ILIKE ? OR k.Yazar ILIKE ? ORDER BY k.KitapID ASC");
            ps.setString(1, key);
            ps.setString(2, key);
            try (ResultSet rs = ps.executeQuery()) {
                setKitapTable(rs);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ----------------- EKLE -----------------
    private void ekle() {
        if (txtBaslik.getText().trim().isEmpty() ||
                txtYazar.getText().trim().isEmpty() ||
                txtYayinevi.getText().trim().isEmpty() ||
                txtBasimYili.getText().trim().isEmpty() ||
                txtToplamAdet.getText().trim().isEmpty() ||
                secilenKategoriId == -1) {

            JOptionPane.showMessageDialog(this, "Zorunlu alanlar boş bırakılamaz!");
            return;
        }

        try {
            int yil = Integer.parseInt(txtBasimYili.getText().trim());
            int adet = Integer.parseInt(txtToplamAdet.getText().trim());

            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO KITAP (Baslik, Yazar, Yayinevi, BasimYili, KategoriID, ToplamAdet, MevcutAdet) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setString(1, txtBaslik.getText());
                ps.setString(2, txtYazar.getText());
                ps.setString(3, txtYayinevi.getText());
                ps.setInt(4, yil);
                ps.setInt(5, secilenKategoriId);
                ps.setInt(6, adet);
                ps.setInt(7, adet);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kitap eklendi.");
                loadKitapTable();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Basım yılı ve toplam adet sayısal olmalı!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ----------------- GÜNCELLE -----------------
    private void guncelle() {
        if (selectedKitapId == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan kitap seçin!");
            return;
        }

        try {
            int yil = Integer.parseInt(txtBasimYili.getText().trim());
            int toplam = Integer.parseInt(txtToplamAdet.getText().trim());

            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE KITAP SET Yazar=?, Yayinevi=?, BasimYili=?, KategoriID=?, ToplamAdet=? WHERE KitapID=?");
                ps.setString(1, txtYazar.getText());
                ps.setString(2, txtYayinevi.getText());
                ps.setInt(3, yil);
                ps.setInt(4, secilenKategoriId);
                ps.setInt(5, toplam);
                ps.setInt(6, selectedKitapId);

                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kitap güncellendi.");
                loadKitapTable();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Basım yılı ve toplam adet sayısal olmalı!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ----------------- SİL -----------------
    private void sil() {
        if (selectedKitapId == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan kitap seçin!");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT COUNT(*) FROM ODUNC WHERE KitapID=? AND TeslimTarihi IS NULL");
            psCheck.setInt(1, selectedKitapId);
            ResultSet rs = psCheck.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "Aktif ödünç var, silinemez!");
                return;
            }

            PreparedStatement ps = conn.prepareStatement("DELETE FROM KITAP WHERE KitapID=?");
            ps.setInt(1, selectedKitapId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Kitap silindi.");
            loadKitapTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    // ----------------- TABLO SEÇİM -----------------
    private void tabloSecim() {
        int row = kitapTable.getSelectedRow();
        if (row >= 0) {
            try {
                selectedKitapId = Integer.parseInt(kitapTable.getValueAt(row, 0).toString());
                txtBaslik.setText(kitapTable.getValueAt(row, 1).toString());
                txtYazar.setText(kitapTable.getValueAt(row, 2).toString());
                txtYayinevi.setText(kitapTable.getValueAt(row, 3).toString());
                txtBasimYili.setText(kitapTable.getValueAt(row, 4).toString());

                // Modelde 5. index KategoriID (gizli olabilir ama burada var sayıyoruz), 6.
                // KategoriAdi
                // Önceki model: ID, Baslik, Yazar, Yayinevi, Yil, KategoriAdi, Toplam, Mevcut
                // Yeni model: ID, Baslik, Yazar, Yayinevi, Yil, KategoriID, KategoriAdi,
                // Toplam, Mevcut

                secilenKategoriId = Integer.parseInt(kitapTable.getValueAt(row, 5).toString());
                secilenKategoriAdi = kitapTable.getValueAt(row, 6).toString();

                txtToplamAdet.setText(kitapTable.getValueAt(row, 7).toString());
                btnKategoriSec.setText(secilenKategoriAdi);
            } catch (Exception e) {
                // Sütun yapısı hatası olursa
            }
        }
    }

    // ----------------- KİTAP TABLO YÜKLE -----------------
    private void loadKitapTable() {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT k.KitapID, k.Baslik, k.Yazar, k.Yayinevi, k.BasimYili, k.KategoriID, kat.KategoriAdi, k.ToplamAdet, k.MevcutAdet "
                                + "FROM KITAP k JOIN KATEGORI kat ON k.KategoriID = kat.KategoriID ORDER BY k.KitapID ASC");
                ResultSet rs = ps.executeQuery()) {

            setKitapTable(rs);
            temizle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void temizle() {
        txtBaslik.setText("");
        txtYazar.setText("");
        txtYayinevi.setText("");
        txtBasimYili.setText("");
        txtToplamAdet.setText("");
        btnKategoriSec.setText("Kategori Seç");
        selectedKitapId = -1;
        secilenKategoriId = -1;
        secilenKategoriAdi = "";
    }

    private void styleButton(JButton b) {
        b.setBackground(new Color(100, 149, 237));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    // ----------------- KATEGORİ YÖNETİMİ EKRANI -----------------
    class KategoriFrame extends JFrame {
        private JTable kategoriTable;
        private JTextField txtKategori;
        private int selectedKategoriIdLocal = -1;

        public KategoriFrame() {
            setTitle("Kategori Yönetimi");
            setSize(500, 400);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            txtKategori = new JTextField(20);
            JButton btnEkle = new JButton("Ekle");
            JButton btnGuncelle = new JButton("Güncelle");
            JButton btnSil = new JButton("Sil");
            styleButton(btnEkle);
            styleButton(btnGuncelle);
            styleButton(btnSil);

            topPanel.add(new JLabel("Kategori Adı:"));
            topPanel.add(txtKategori);
            topPanel.add(btnEkle);
            topPanel.add(btnGuncelle);
            topPanel.add(btnSil);

            kategoriTable = new JTable();
            JScrollPane scrollPane = new JScrollPane(kategoriTable);

            add(topPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);

            loadKategoriTable();

            btnEkle.addActionListener(e -> ekle());
            btnGuncelle.addActionListener(e -> guncelle());
            btnSil.addActionListener(e -> sil());
            kategoriTable.getSelectionModel().addListSelectionListener(e -> tabloSecim());

            setVisible(true);
        }

        private void loadKategoriTable() {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement("SELECT KategoriID, KategoriAdi FROM KATEGORI");
                    ResultSet rs = ps.executeQuery()) {

                DefaultTableModel model = new DefaultTableModel(new String[] { "ID", "Kategori" }, 0);
                while (rs.next()) {
                    model.addRow(new Object[] { rs.getInt(1), rs.getString(2) });
                }
                kategoriTable.setModel(model);
                temizle();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        private void tabloSecim() {
            int row = kategoriTable.getSelectedRow();
            if (row >= 0) {
                selectedKategoriIdLocal = Integer.parseInt(kategoriTable.getValueAt(row, 0).toString());
                txtKategori.setText(kategoriTable.getValueAt(row, 1).toString());

                // Seçilen kategori ana ekrana aktarılır
                secilenKategoriId = selectedKategoriIdLocal;
                secilenKategoriAdi = txtKategori.getText();
                btnKategoriSec.setText(secilenKategoriAdi);
            }
        }

        private void ekle() {
            if (txtKategori.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kategori adı boş olamaz!");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO KATEGORI (KategoriAdi) VALUES (?)")) {
                ps.setString(1, txtKategori.getText().trim());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kategori eklendi.");
                loadKategoriTable(); // Temizle bu metodun içinde çağrılacak
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        private void guncelle() {
            if (selectedKategoriIdLocal == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen bir kategori seçin!");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn
                            .prepareStatement("UPDATE KATEGORI SET KategoriAdi=? WHERE KategoriID=?")) {
                ps.setString(1, txtKategori.getText().trim());
                ps.setInt(2, selectedKategoriIdLocal);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Kategori güncellendi.");
                loadKategoriTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        private void sil() {
            if (selectedKategoriIdLocal == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen bir kategori seçin!");
                return;
            }
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement psCheck = conn.prepareStatement(
                            "SELECT COUNT(*) FROM KITAP WHERE KategoriID=?")) {

                psCheck.setInt(1, selectedKategoriIdLocal);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "Bu kategoriye ait kitap var, silinemez!");
                    return;
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM KATEGORI WHERE KategoriID=?")) {
                    ps.setInt(1, selectedKategoriIdLocal);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Kategori silindi.");
                    loadKategoriTable();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        private void temizle() {
            txtKategori.setText("");
            selectedKategoriIdLocal = -1;
        }
    }

    // ----------------- KATEGORİ SEÇİM EKRANI -----------------
    class KategoriSecFrame extends JFrame {
        private JTable secKategoriTable;

        public KategoriSecFrame() {
            setTitle("Kategori Seç");
            setSize(400, 300);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            secKategoriTable = new JTable();
            JScrollPane scrollPane = new JScrollPane(secKategoriTable);
            add(scrollPane, BorderLayout.CENTER);

            loadSecKategoriTable();
            secKategoriTable.getSelectionModel().addListSelectionListener(e -> {
                int row = secKategoriTable.getSelectedRow();
                if (row >= 0) {
                    secilenKategoriId = Integer.parseInt(secKategoriTable.getValueAt(row, 0).toString());
                    secilenKategoriAdi = secKategoriTable.getValueAt(row, 1).toString();
                    btnKategoriSec.setText(secilenKategoriAdi);
                    dispose(); // seçim yapıldıktan sonra pencereyi kapat
                }
            });

            setVisible(true);
        }

        private void loadSecKategoriTable() {
            try (Connection conn = DatabaseConnection.getConnection();
                    PreparedStatement ps = conn.prepareStatement("SELECT KategoriID, KategoriAdi FROM KATEGORI");
                    ResultSet rs = ps.executeQuery()) {

                DefaultTableModel model = new DefaultTableModel(new String[] { "ID", "Kategori" }, 0);
                while (rs.next()) {
                    model.addRow(new Object[] { rs.getInt(1), rs.getString(2) });
                }
                secKategoriTable.setModel(model);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    // ----------------- MAIN -----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KitapFrame("Admin"));
    }

    // ----------------- YARDIMCI METOT -----------------
    // ----------------- YARDIMCI METOT -----------------
    private void setKitapTable(ResultSet rs) {
        try {
            // Sütunlar: ID(0), Baslik(1), Yazar(2), Yayinevi(3), Yil(4), KatID(5),
            // KatAdi(6), Toplam(7), Mevcut(8)
            DefaultTableModel model = new DefaultTableModel(
                    new String[] { "ID", "Başlık", "Yazar", "Yayınevi", "Basım Yılı", "KategoriID", "Kategori",
                            "Toplam", "Mevcut" },
                    0) {
                // KategoriID sütununu düzenlenemez yap (gerçi hepsi öyle ama UI'da göstermek
                // istemeyebiliriz)
            };

            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("KitapID"),
                        rs.getString("Baslik"),
                        rs.getString("Yazar"),
                        rs.getString("Yayinevi"),
                        rs.getInt("BasimYili"),
                        rs.getInt("KategoriID"), // Yeni sütun
                        rs.getString("KategoriAdi"),
                        rs.getInt("ToplamAdet"),
                        rs.getInt("MevcutAdet")
                });
            }
            kitapTable.setModel(model);

            // KategoriID sütununu (index 5) gizleyelim ki kafa karıştırmasın
            kitapTable.getColumnModel().getColumn(5).setMinWidth(0);
            kitapTable.getColumnModel().getColumn(5).setMaxWidth(0);
            kitapTable.getColumnModel().getColumn(5).setWidth(0);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
