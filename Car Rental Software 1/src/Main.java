import system.CarRentalGUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Set the Look and Feel to Nimbus (Modern Style)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus isn't available, it will just use the default
        }

        // 2. Launch the GUI
        SwingUtilities.invokeLater(() -> {
            new CarRentalGUI().setVisible(true);
        });
    }
}