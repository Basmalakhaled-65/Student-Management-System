package studentmanagement;

import javax.swing.SwingUtilities;
import studentmanagement.ui.MainFrame;

/** Application entry point. */
public class Main {
    public static void main(String[] args) {
        // Swing components must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
