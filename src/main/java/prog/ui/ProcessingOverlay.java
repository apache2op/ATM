package prog.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Animated "Processing..." overlay shown during verification, cash dispensing,
 * account creation and similar operations.
 */
public class ProcessingOverlay extends JPanel {

    private String message = "";
    private int progress;
    private int spinnerPhase;
    private Timer timer;
    private Runnable onDone;
    private boolean running;

    public ProcessingOverlay() {
        setOpaque(false);
        setVisible(false);
        MouseAdapter blocker = new MouseAdapter() { };
        addMouseListener(blocker);
        addMouseMotionListener(blocker);
        addMouseWheelListener(blocker);
    }

    public boolean isRunning() {
        return running;
    }

    public void start(String message, int durationMs, Runnable onDone) {
        if (running) {
            return;
        }
        this.message = (message == null) ? "" : message;
        this.onDone = onDone;
        this.running = true;
        this.progress = 0;
        this.spinnerPhase = 0;
        setVisible(true);

        final long startTime = System.currentTimeMillis();
        final int duration = Math.max(250, durationMs);
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(25, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            progress = (int) Math.min(100, (elapsed * 100) / duration);
            spinnerPhase = (spinnerPhase + 1) % 12;
            repaint();
            if (elapsed >= duration) {
                timer.stop();
                running = false;
                setVisible(false);
                if (this.onDone != null) {
                    this.onDone.run();
                }
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!running) {
            return;
        }
        double scale = getWidth() / 704.0;
        int logicalWidth = 704;
        int logicalHeight = 616;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.scale(scale, scale);
        g2.setColor(new Color(3, 10, 20, 195));
        g2.fillRect(0, 0, logicalWidth, logicalHeight);

        int boxWidth = 430;
        int boxHeight = 170;
        int x = (logicalWidth - boxWidth) / 2;
        int y = (logicalHeight - boxHeight) / 2;

        g2.setColor(new Color(18, 24, 31, 248));
        g2.fillRoundRect(x, y, boxWidth, boxHeight, 18, 18);
        g2.setColor(Theme.GOLD);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x, y, boxWidth, boxHeight, 18, 18);

        int cx = logicalWidth / 2;
        int cy = y + 44;
        for (int i = 0; i < 12; i++) {
            double angle = (2 * Math.PI * i) / 12;
            int dotX = (int) (cx + Math.cos(angle) * 22);
            int dotY = (int) (cy + Math.sin(angle) * 22);
            int alpha = (i == spinnerPhase) ? 255 : 55 + (i * 15) % 140;
            int size = (i == spinnerPhase) ? 8 : 5;
            g2.setColor(new Color(88, 226, 120, alpha));
            g2.fillOval(dotX - size / 2, dotY - size / 2, size, size);
        }

        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        int msgWidth = g2.getFontMetrics().stringWidth(message);
        g2.drawString(message, (logicalWidth - msgWidth) / 2, y + 104);

        int barX = x + 40;
        int barY = y + 126;
        int barWidth = boxWidth - 80;
        int barHeight = 14;
        g2.setColor(new Color(255, 255, 255, 35));
        g2.fillRoundRect(barX, barY, barWidth, barHeight, 10, 10);
        g2.setColor(Theme.SUCCESS);
        int fillWidth = (barWidth * progress) / 100;
        if (fillWidth > 0) {
            g2.fillRoundRect(barX, barY, fillWidth, barHeight, 10, 10);
        }
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(Theme.MUTED);
        String percent = progress + "%";
        g2.drawString(percent, barX + barWidth - g2.getFontMetrics().stringWidth(percent), barY - 6);
        g2.dispose();
    }
}
