import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import com.formdev.flatlaf.FlatLightLaf;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.out.println("Failed to initialize FlatLaf");
        }
        SwingUtilities.invokeLater(() -> new LoginFrame());
    }
}