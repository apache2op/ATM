package prog.ui;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** Logout / card-removal screen that returns to the welcome screen automatically. */
public class ThankYouScreen extends BaseScreen {

    public ThankYouScreen(AtmKiosk kiosk) {
        super(kiosk);
        addHeader("THANK YOU", "Please collect your card and receipt");

        JLabel big = new JLabel("THANK YOU FOR BANKING WITH DEV BANK", SwingConstants.CENTER);
        big.setFont(new Font("Segoe UI", Font.BOLD, 23));
        big.setForeground(Theme.GOLD);
        big.setBounds(32, 190, 640, 40);
        add(big);

        JLabel message = new JLabel("Please collect your card", SwingConstants.CENTER);
        message.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        message.setForeground(Theme.TEXT);
        message.setBounds(32, 244, 640, 28);
        add(message);

        JLabel secure = new JLabel("Your session has ended securely.", SwingConstants.CENTER);
        secure.setFont(Theme.BODY);
        secure.setForeground(Theme.MUTED);
        secure.setBounds(32, 280, 640, 24);
        add(secure);

        JLabel demo = new JLabel("DEMO SIMULATION · No real card or currency was issued", SwingConstants.CENTER);
        demo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        demo.setForeground(Theme.GOLD);
        demo.setBounds(32, 324, 640, 22);
        add(demo);

        Timer timer = new Timer(2200, e -> kiosk.showScreen(new LoginScreen(kiosk)));
        timer.setRepeats(false);
        timer.start();
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(new String[]{"", "", "", ""}, new String[]{"", "", "", ""});
    }
}
