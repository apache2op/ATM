package prog;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import prog.ui.AtmKiosk;
import prog.util.AtmException;
import prog.util.DatabaseInitializer;

/**
 * Application entry point (Main-Class in the runnable JAR).
 * Connects to MySQL, prepares the tables/demo account, then opens the ATM kiosk.
 */
public class Main {

    public static void main(String[] args) {
        try {
            DatabaseInitializer.initialize();
        } catch (AtmException ex) {
            JOptionPane.showMessageDialog(null,
                    ex.getMessage(),
                    "ATM Startup Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> new AtmKiosk().start());
    }
}
