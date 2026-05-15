// =============================================================
// GuessTheNumber.java — MAIN CLASS (Entry Point)
// This is the starting point of the game.
// It creates the window and adds the game panel to it.
// =============================================================

import javax.swing.*;   // For JFrame, Swing components
import java.awt.*;      // For Dimension, layouts

public class GuessTheNumber {

    // ---- Main method: program starts here ----
    public static void main(String[] args) {

        // Try to set "Nimbus" look and feel (makes UI look modern)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus isn't available, the default look is used
            System.out.println("Nimbus not available, using default theme.");
        }

        // Use SwingUtilities to ensure GUI runs on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {

            // Create the main window (JFrame)
            JFrame frame = new JFrame("🎯 Guess the Number");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close on X
            frame.setSize(540, 780);                               // Window size
            frame.setMinimumSize(new Dimension(460, 680));         // Minimum size
            frame.setLocationRelativeTo(null);                     // Center on screen

            // Create our game panel and add it to the window
            GamePanel gamePanel = new GamePanel();
            frame.setContentPane(gamePanel);

            // Show the window
            frame.setVisible(true);
        });
    }
}
