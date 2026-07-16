package vcds;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Set cross-platform system look and feel for native file choosers and dialogs
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fallback to default Swing Look and Feel if system fails
        }

        // Run UI on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            AppUI app = new AppUI();
            app.setVisible(true);
        });
    }
}
