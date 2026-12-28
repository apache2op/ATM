package prog.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import prog.model.Account;

/** Shared success screen with an animated check mark, used after deposit, withdrawal and PIN change. */
public class SuccessScreen extends BaseScreen {

    private final Account account;
    private float checkProgress;
    private Timer animationTimer;

    public SuccessScreen(AtmKiosk kiosk, Account account, String title, String subtitle, String[] lines) {
        super(kiosk);
        this.account = account;
        addHeader(title, subtitle);

        for (int i = 0; i < lines.length && i < 4; i++) {
            JLabel line = new JLabel(lines[i], SwingConstants.CENTER);
            line.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            line.setForeground(Theme.TEXT);
            line.setBounds(32, 288 + i * 30, 640, 26);
            add(line);
        }

        KioskButton menuButton = new KioskButton("MAIN MENU", KioskButton.Style.SUCCESS);
        menuButton.setBounds(150, 444, 180, 46);
        menuButton.addActionListener(e -> openMenu());
        add(menuButton);

        KioskButton exitButton = new KioskButton("EXIT", KioskButton.Style.ACTION);
        exitButton.setBounds(374, 444, 180, 46);
        exitButton.addActionListener(e -> kiosk.showScreen(new ThankYouScreen(kiosk)));
        add(exitButton);

        startCheckAnimation();
        SoundPlayer.playSuccess();
    }

    private void startCheckAnimation() {
        checkProgress = 0f;
        animationTimer = new Timer(20, e -> {
            checkProgress += 0.045f;
            if (checkProgress >= 1f) {
                checkProgress = 1f;
                animationTimer.stop();
            }
            repaint();
        });
        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (checkProgress <= 0f) {
            return;
        }
        // Scale the animated check mark with the screen size
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.scale(getWidth() / 704.0, getWidth() / 704.0);
        int cx = 352;
        int cy = 168;
        int radius = 42;

        g2.setColor(new Color(34, 197, 94, (int) (35 + 45 * checkProgress)));
        g2.fillOval(cx - radius - 12, cy - radius - 12, (radius + 12) * 2, (radius + 12) * 2);
        g2.setColor(new Color(8, 24, 36));
        g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Theme.SUCCESS);
        int circleDegrees = (int) (360 * Math.min(1f, checkProgress / 0.6f));
        g2.drawArc(cx - radius, cy - radius, radius * 2, radius * 2, 90, -circleDegrees);

        if (checkProgress > 0.45f) {
            float markProgress = Math.min(1f, (checkProgress - 0.45f) / 0.55f);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 18, cy + 2, cx - 4, cy + 16);
            if (markProgress > 0.4f) {
                g2.drawLine(cx - 4, cy + 16, cx + 22, cy - 16);
            }
        }
        g2.dispose();
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"MAIN MENU", "", "", ""},
                new String[]{"EXIT", "", "", ""});
    }

    @Override
    public void onEnter() {
        openMenu();
    }

    @Override
    public void onCancel() {
        openMenu();
    }

    @Override
    public void onFunctionKey(int index) {
        if (index == 0) {
            openMenu();
        } else if (index == 4) {
            kiosk.showScreen(new ThankYouScreen(kiosk));
        }
    }

    private void openMenu() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }
}
