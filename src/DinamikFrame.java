import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class DinamikFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField txtBaslik, txtYazar, txtMinYil, txtMaxYil;
    private JComboBox<Item> cmbKategori;
    private JCheckBox chkMevcut;
    private JComboBox<String> cmbSortCol, cmbSortDir;

    public DinamikFrame() {
        setTitle("Dinamik Kitap Arama");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(mainPanel);

        model = new DefaultTableModel(
                new String[] { "KitapID", "Baslik", "Yazar", "KategoriID", "BasimYili", "MevcutAdet" }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBackground(new Color(245, 245, 255));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row1.setBackground(new Color(245, 245, 255));
        txtBaslik = new JTextField(15);
        txtYazar = new JTextField(15);
        row1.add(new JLabel("Kitap Adı:"));
        row1.add(txtBaslik);
        row1.add(new JLabel("Yazar:"));
        row1.add(txtYazar);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row2.setBackground(new Color(245, 245, 255));
        cmbKategori = new JComboBox<>();
        txtMinYil = new JTextField(5);
        txtMaxYil = new JTextField(5);
        row2.add(new JLabel("Kategori:"));
        row2.add(cmbKategori);
        row2.add(new JLabel("Basım Yılı Min:"));
        row2.add(txtMinYil);
        row2.add(new JLabel("Max:"));
        row2.add(txtMaxYil);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        row3.setBackground(new Color(245, 245, 255));
        chkMevcut = new JCheckBox("Sadece mevcut kitaplar");
        row3.add(chkMevcut);

        filterPanel.add(row1);
        filterPanel.add(row2);
        filterPanel.add(row3);
        mainPanel.add(filterPanel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setBackground(new Color(245, 245, 255));

        JButton btnAra = new JButton("Ara");
        JButton btnExcel = new JButton("Export Excel");
        JButton btnPdf = new JButton("Export PDF");
        cmbSortCol = new JComboBox<>(new String[] { "Baslik", "Yazar", "BasimYili" });
        cmbSortDir = new JComboBox<>(new String[] { "Artan", "Azalan" });

        for (JButton btn : new JButton[] { btnAra, btnExcel, btnPdf }) {
            btn.setBackground(new Color(100, 149, 237));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnPanel.add(btn);
        }

        btnPanel.add(new JLabel("Sırala:"));
        btnPanel.add(cmbSortCol);
        btnPanel.add(cmbSortDir);

        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        btnAra.addActionListener(e -> dinamikAra());
        btnExcel.addActionListener(e -> exportExcel());
        btnPdf.addActionListener(e -> exportPdf());

        loadKategori();

        setVisible(true);
    }

    private void loadKategori() {
        try (Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery("SELECT KategoriID, KategoriAdi FROM KATEGORI ORDER BY KategoriAdi")) {
            cmbKategori.addItem(new Item(0, ""));
            while (rs.next()) {
                cmbKategori.addItem(new Item(rs.getInt("KategoriID"), rs.getString("KategoriAdi")));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Kategori yükleme hatası: " + ex.getMessage());
        }
    }

    private void dinamikAra() {
        model.setRowCount(0);
        String sql = "SELECT * FROM sp_KitapAra(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setObject(1, emptyToNull(txtBaslik.getText()));
            ps.setObject(2, emptyToNull(txtYazar.getText()));
            Item kategori = (Item) cmbKategori.getSelectedItem();
            ps.setObject(3, (kategori == null || kategori.id == 0) ? null : kategori.id);
            ps.setObject(4, parseIntOrNull(txtMinYil.getText()));
            ps.setObject(5, parseIntOrNull(txtMaxYil.getText()));
            ps.setBoolean(6, chkMevcut.isSelected());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getInt("KitapID"),
                        rs.getString("Baslik"),
                        rs.getString("Yazar"),
                        rs.getInt("KategoriID"),
                        rs.getInt("BasimYili"),
                        rs.getInt("MevcutAdet")
                });
            }

            String col = cmbSortCol.getSelectedItem().toString();
            boolean asc = cmbSortDir.getSelectedItem().toString().equals("Artan");
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);
            int colIndex = table.getColumnModel().getColumnIndex(col);
            List<RowSorter.SortKey> keys = new ArrayList<>();
            keys.add(new RowSorter.SortKey(colIndex, asc ? SortOrder.ASCENDING : SortOrder.DESCENDING));
            sorter.setSortKeys(keys);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Arama hatası: " + ex.getMessage());
        }
    }

    private void exportExcel() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Excel olarak kaydet");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                // Eğer uzantı yoksa .xlsx ekle
                if (!file.getName().toLowerCase().endsWith(".xls")) {
                    file = new java.io.File(file.getAbsolutePath() + ".xls");
                }

                // Workbook try-with-resources ile açılıyor
                try (Workbook wb = new HSSFWorkbook()) {
                    Sheet sheet = wb.createSheet("Kitaplar");

                    // Başlıklar
                    Row header = sheet.createRow(0);
                    for (int i = 0; i < model.getColumnCount(); i++) {
                        Cell cell = header.createCell(i);
                        cell.setCellValue(model.getColumnName(i));
                    }
                    // Satırlar
                    for (int r = 0; r < model.getRowCount(); r++) {
                        Row row = sheet.createRow(r + 1);
                        for (int c = 0; c < model.getColumnCount(); c++) {
                            row.createCell(c).setCellValue(model.getValueAt(r, c).toString());
                        }
                    }
                    // Dosyaya yaz
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(file)) {
                        wb.write(fos);
                    }
                }

                JOptionPane.showMessageDialog(this, "Excel export tamamlandı!");
            }
        } catch (Exception ex) {
            ex.printStackTrace(); // Hata varsa konsola yaz
            JOptionPane.showMessageDialog(this, "Excel export hatası: " + ex.getMessage());
        }
    }

    private void exportPdf() {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("PDF olarak kaydet");
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new java.io.File(file.getAbsolutePath() + ".pdf");
                }
                Document doc = new Document();
                PdfWriter.getInstance(doc, new java.io.FileOutputStream(file));
                doc.open();

                PdfPTable pdfTable = new PdfPTable(model.getColumnCount());
                for (int i = 0; i < model.getColumnCount(); i++) {
                    pdfTable.addCell(model.getColumnName(i));
                }

                for (int r = 0; r < model.getRowCount(); r++) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        pdfTable.addCell(model.getValueAt(r, c).toString());
                    }
                }

                doc.add(pdfTable);
                doc.close();
                JOptionPane.showMessageDialog(this, "PDF export tamamlandı!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF export hatası: " + ex.getMessage());
        }
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static Integer parseIntOrNull(String s) {
        try {
            return (s == null || s.isBlank()) ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static class Item {
        final int id;
        final String label;

        Item(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
