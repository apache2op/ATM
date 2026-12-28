package prog.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.AffineTransform;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Holds the current screen, runs fade transitions, shows the processing overlay,
 * paints the date/time in the top-right corner of the screen, and draws the
 * "DEMO SIMULATION" watermark over every screen. Scales with the window size.
 */
public class ScreenHost extends JPanel {

    public static final int WIDTH = 704;
    public static final int HEIGHT = 616;

    private final ProcessingOverlay overlay;
    private BaseScreen currentScreen;
    private float fadeAlpha;
    private Timer fadeTimer;
    private String dateText = "";
    private String timeText = "";

    public ScreenHost() {
        setLayout(null);
        setOpaque(true);
        setBackground(new Color(5, 12, 24));
        setBounds(92, 68, WIDTH, HEIGHT);

        overlay = new ProcessingOverlay();
        overlay.setBounds(0, 0, WIDTH, HEIGHT);
        add(overlay);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutForSize();
            }
        });
    }

    public void setClockText(String dateText, String timeText) {
        this.dateText = (dateText == null) ? "" : dateText;
        this.timeText = (timeText == null) ? "" : timeText;
        repaint();
    }

    public void refreshLayout() {
        layoutForSize();
    }

    private void layoutForSize() {
        overlay.setBounds(0, 0, getWidth(), getHeight());
        if (currentScreen != null) {
            currentScreen.setBounds(0, 0, getWidth(), getHeight());
            UiScaler.applyChildren(currentScreen, getWidth() / (double) WIDTH);
        }
        repaint();
    }

    public void showScreen(BaseScreen screen) {
        if (overlay.isRunning()) {
            return;
        }
        if (currentScreen != null) {
            remove(currentScreen);
        }
        currentScreen = screen;
        int width = Math.max(1, getWidth());
        int height = Math.max(1, getHeight());
        screen.setBounds(0, 0, width, height);
        UiScaler.applyChildren(screen, width / (double) WIDTH);
        add(screen);
        setComponentZOrder(overlay, 0);
        revalidate();
        repaint();
        screen.onShown();
        startFade();
    }

    public BaseScreen getCurrentScreen() {
        return currentScreen;
    }

    public boolean isBusy() {
        return overlay.isRunning();
    }

    public void showProcessing(String message, int durationMs, Runnable onDone) {
        if (currentScreen != null) {
            setEnabledDeep(currentScreen, false);
        }
        overlay.setBounds(0, 0, getWidth(), getHeight());
        overlay.start(message, durationMs, () -> {
            BaseScreen finishedScreen = currentScreen;
            if (finishedScreen != null) {
                setEnabledDeep(finishedScreen, true);
            }
            if (onDone != null) {
                onDone.run();
            }
        });
    }

    private void setEnabledDeep(Component component, boolean enabled) {
        component.setEnabled(enabled);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                setEnabledDeep(child, enabled);
            }
        }
    }

    private void startFade() {
        fadeAlpha = 0.65f;
        if (fadeTimer != null) {
            fadeTimer.stop();
        }
        fadeTimer = new Timer(20, e -> {
            fadeAlpha -= 0.08f;
            if (fadeAlpha <= 0f) {
                fadeAlpha = 0f;
                fadeTimer.stop();
            }
            repaint();
        });
        fadeTimer.start();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double scale = getWidth() / (double) WIDTH;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.scale(scale, scale);

        // Subtle glass reflection on the black screen
        g2.setColor(new Color(255, 255, 255, 9));
        g2.fillPolygon(new int[]{0, 180, 0}, new int[]{0, 0, 280}, 3);

        // Diagonal translucent watermark repeated over the screen
        AffineTransform original = g2.getTransform();
        g2.rotate(-Math.toRadians(28), WIDTH / 2.0, HEIGHT / 2.0);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.setColor(new Color(255, 255, 255, 24));
        for (int y = -220; y < HEIGHT + 260; y += 130) {
            for (int x = -320; x < WIDTH + 320; x += 310) {
                g2.drawString("DEMO SIMULATION", x, y);
            }
        }
        g2.setTransform(original);

        // Date and time inside the screen, top-right corner
        int clockWidth = 156;
        int clockHeight = 42;
        int clockX = WIDTH - clockWidth - 10;
        int clockY = 7;
        g2.setColor(new Color(0, 0, 0, 115));
        g2.fillRoundRect(clockX, clockY, clockWidth, clockHeight, 10, 10);
        g2.setColor(new Color(88, 226, 120, 130));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(clockX, clockY, clockWidth, clockHeight, 10, 10);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(Theme.MUTED);
        g2.drawString(dateText, clockX + clockWidth - 8 - g2.getFontMetrics().stringWidth(dateText),
                clockY + 14);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString(timeText, clockX + clockWidth - 8 - g2.getFontMetrics().stringWidth(timeText),
                clockY + 33);

        // Corner watermark badge (bottom-right, above the footer hint)
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        String badge = "DEMO SIMULATION";
        FontMetrics fm = g2.getFontMetrics();
        int badgeWidth = fm.stringWidth(badge) + 20;
        int badgeX = WIDTH - badgeWidth - 10;
        int badgeY = HEIGHT - 56;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRoundRect(badgeX, badgeY, badgeWidth, 22, 11, 11);
        g2.setColor(new Color(255, 200, 87, 230));
        g2.drawRoundRect(badgeX, badgeY, badgeWidth, 22, 11, 11);
        g2.drawString(badge, badgeX + 10, badgeY + 15);
        g2.dispose();

        // Fade effect when switching screens (uses physical size)
        if (fadeAlpha > 0f) {
            Graphics2D fade = (Graphics2D) g.create();
            fade.setColor(new Color(3, 8, 18, Math.min(255, (int) (fadeAlpha * 255))));
            fade.fillRect(0, 0, getWidth(), getHeight());
            fade.dispose();
        }
    }
}
