import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CezaFrame extends JFrame {
    private final JTable cezaTable;
    private final JComboBox<UyeItem> cmbUye;
    private final JLabel lblToplamBorc;
    private final JTextField txtBas;
    private final JTextField txtBit;

    public CezaFrame() {
        setTitle("Ceza Görüntüleme");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(new Color(245, 245, 255));

        cmbUye = new JComboBox<>();
        cmbUye.setPreferredSize(new Dimension(200, 25));

        txtBas = new JTextField(10);
        txtBit = new JTextField(10);

        JButton btnListele = new JButton("Listele");
        btnListele.setBackground(new Color(100, 149, 237));
        btnListele.setForeground(Color.WHITE);
        btnListele.setFont(new Font("Segoe UI", Font.BOLD, 13));

        top.add(new JLabel("Üye:"));
        top.add(cmbUye);
        top.add(new JLabel("Başlangıç (YYYY-MM-DD):"));
        top.add(txtBas);
        top.add(new JLabel("Bitiş (YYYY-MM-DD):"));
        top.add(txtBit);
        top.add(btnListele);

        cezaTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(cezaTable);

        lblToplamBorc = new JLabel("Toplam Borç: 0 TL");
        lblToplamBorc.setHorizontalAlignment(SwingConstants.CENTER);
        lblToplamBorc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblToplamBorc.setOpaque(true);
        lblToplamBorc.setBackground(new Color(245, 245, 255));

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(lblToplamBorc, BorderLayout.SOUTH);

        btnListele.addActionListener(e -> loadCeza());

        loadUyeCombo();
        setVisible(true);
    }

    private void loadUyeCombo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT UyeID, Ad || ' ' || Soyad AS AdSoyad FROM UYE ORDER BY Ad, Soyad");
             ResultSet rs = ps.executeQuery()) {

            cmbUye.removeAllItems();
            while (rs.next()) {
                cmbUye.addItem(new UyeItem(
                        rs.getInt("UyeID"),
                        rs.getString("AdSoyad")
                ));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Üye yükleme hatası: " + ex.getMessage());
        }
    }

    private void loadCeza() {
        UyeItem uye = (UyeItem) cmbUye.getSelectedItem();
        if (uye == null) {
            JOptionPane.showMessageDialog(this, "Üye seçiniz.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            String sql = "SELECT Tarih, Tutar FROM CEZA WHERE UyeID = ?";
            if (!txtBas.getText().trim().isEmpty()) sql += " AND Tarih >= ?";
            if (!txtBit.getText().trim().isEmpty()) sql += " AND Tarih <= ?";
            sql += " ORDER BY Tarih DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            int idx = 1;
            ps.setInt(idx++, uye.id);

            if (!txtBas.getText().trim().isEmpty()) {
                ps.setDate(idx++, Date.valueOf(txtBas.getText().trim()));
            }
            if (!txtBit.getText().trim().isEmpty()) {
                ps.setDate(idx++, Date.valueOf(txtBit.getText().trim()));
            }

            ResultSet rs = ps.executeQuery();
            DefaultTableModel model =
                    new DefaultTableModel(new String[]{"Tarih", "Tutar"}, 0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getDate("Tarih"),
                        rs.getBigDecimal("Tutar")
                });
            }
            cezaTable.setModel(model);

            // ✅ CAST YOK — fonksiyon zaten doğru tipte dönüyor
            PreparedStatement ps2 = conn.prepareStatement(
                "SELECT ToplamCeza FROM sp_UyeOzetRapor(?)"
            );
            ps2.setInt(1, uye.id);

            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                lblToplamBorc.setText(
                    "Toplam Borç: " + rs2.getBigDecimal("ToplamCeza") + " TL"
                );
            } else {
                lblToplamBorc.setText("Toplam Borç: 0 TL");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Listeleme hatası: " + ex.getMessage());
        }
    }

    static class UyeItem {
        final int id;
        final String label;
        UyeItem(int id, String label) {
            this.id = id;
            this.label = label;
        }
        @Override
        public String toString() {
            return label;
        }
    }
}
