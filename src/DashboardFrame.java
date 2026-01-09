import java.awt.*;
import javax.swing.*;

public class DashboardFrame extends JFrame {
    private final String kullaniciAdi;
    private final String rol;
    private final int kullaniciID;

    public DashboardFrame(int kullaniciID, String kullaniciAdi, String rol) {
        this.kullaniciID = kullaniciID;
        this.kullaniciAdi = kullaniciAdi;
        this.rol = rol;

        setTitle("Kütüphane Yönetim Sistemi - Ana Menü");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(240, 242, 245));
        setContentPane(root);

        // Üst panel: menü bar + hoş geldin label
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(buildMenuBar(), BorderLayout.NORTH);

        JLabel title = new JLabel(
                "Hoş geldin, " + (kullaniciAdi == null ? "Kullanıcı" : kullaniciAdi) + " (" + rol + ")!");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        topPanel.add(title, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Ortada butonlar
        root.add(buildCenterButtons(), BorderLayout.CENTER);

        // En altta status bar
        root.add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        menuBar.setBackground(new Color(230, 233, 236));
        Font menuFont = new Font("Segoe UI", Font.PLAIN, 15);

        JMenu menuUye = new JMenu("Üye Yönetimi");
        menuUye.setFont(menuFont);
        JMenuItem miUye = new JMenuItem("Üye Paneli");
        miUye.addActionListener(e -> new UyeFrame(rol).setVisible(true));
        menuUye.add(miUye);

        JMenu menuKitap = new JMenu("Kitap Yönetimi");
        menuKitap.setFont(menuFont);
        JMenuItem miKitap = new JMenuItem("Kitap Paneli");
        miKitap.addActionListener(e -> new KitapFrame(rol).setVisible(true));
        menuKitap.add(miKitap);

        JMenu menuOdunc = new JMenu("Ödünç İşlemleri");
        menuOdunc.setFont(menuFont);
        JMenuItem miOdunc = new JMenuItem("Ödünç Paneli");
        miOdunc.addActionListener(e -> new OduncFrame(kullaniciID).setVisible(true));
        menuOdunc.add(miOdunc);

        JMenu menuCeza = new JMenu("Ceza Görüntüleme");
        menuCeza.setFont(menuFont);
        JMenuItem miCeza = new JMenuItem("Ceza Paneli");
        miCeza.addActionListener(e -> new CezaFrame().setVisible(true));
        menuCeza.add(miCeza);

        JMenu menuRapor = new JMenu("Raporlar");
        menuRapor.setFont(menuFont);
        JMenuItem miRapor = new JMenuItem("Rapor Paneli");
        miRapor.addActionListener(e -> new RaporFrame().setVisible(true));
        menuRapor.add(miRapor);

        JMenu menuDinamik = new JMenu("Dinamik Sorgu");
        menuDinamik.setFont(menuFont);
        JMenuItem miDinamik = new JMenuItem("Dinamik Panel");
        miDinamik.addActionListener(e -> new DinamikFrame().setVisible(true));
        menuDinamik.add(miDinamik);

        JMenu menuOturum = new JMenu("Oturum");
        menuOturum.setFont(menuFont);
        JMenuItem miCikis = new JMenuItem("Çıkış");
        miCikis.setFont(new Font("Segoe UI", Font.BOLD, 14));
        miCikis.addActionListener(e -> {
            int onay = JOptionPane.showConfirmDialog(this, "Çıkmak istiyor musun?", "Onay", JOptionPane.YES_NO_OPTION);
            if (onay == JOptionPane.YES_OPTION) {
                dispose();
            }
        });
        menuOturum.add(miCikis);

        menuBar.add(menuUye);
        menuBar.add(menuKitap);
        menuBar.add(menuOdunc);
        menuBar.add(menuCeza);
        menuBar.add(menuRapor);
        menuBar.add(menuDinamik);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(menuOturum);

        return menuBar;
    }

    private JComponent buildCenterButtons() {
        JPanel card = new JPanel(new GridLayout(2, 3, 20, 20));
        card.setBackground(new Color(240, 242, 245));
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JButton btnUye = createPrimaryButton("Üye Yönetimi");
        JButton btnKitap = createPrimaryButton("Kitap Yönetimi");
        JButton btnOdunc = createPrimaryButton("Ödünç İşlemleri");
        JButton btnCeza = createPrimaryButton("Ceza Görüntüleme");
        JButton btnRapor = createPrimaryButton("Raporlar");
        JButton btnDinamik = createPrimaryButton("Dinamik Sorgu");

        card.add(btnUye);
        card.add(btnKitap);
        card.add(btnOdunc);
        card.add(btnCeza);
        card.add(btnRapor);
        card.add(btnDinamik);

        btnUye.addActionListener(e -> new UyeFrame(rol).setVisible(true));
        btnKitap.addActionListener(e -> new KitapFrame(rol).setVisible(true));
        btnOdunc.addActionListener(e -> new OduncFrame(kullaniciID).setVisible(true));
        btnCeza.addActionListener(e -> new CezaFrame().setVisible(true));
        btnRapor.addActionListener(e -> new RaporFrame().setVisible(true));
        btnDinamik.addActionListener(e -> new DinamikFrame().setVisible(true));

        return card;
    }

    private JButton createPrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(200, 210, 220));
        b.setForeground(Color.DARK_GRAY);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setPreferredSize(new Dimension(240, 80));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        return b;
    }

    private JComponent buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBackground(new Color(230, 233, 236));
        status.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel right = new JLabel("Aktif kullanıcı: " + (kullaniciAdi == null ? "-" : kullaniciAdi) + " | Rol: " + rol);
        right.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        status.add(right, BorderLayout.EAST);
        return status;
    }
}