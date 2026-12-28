package prog.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Paints the realistic silver ATM body: brushed-metal panels, recessed black glass bezel,
 * receipt/card/cash slots, contactless pad, keypad plate and cash dispensing animation.
 * The whole body is drawn in a fixed 1160x900 logical space and scaled uniformly to fit
 * the resizable window, centered on a dark surround.
 */
public class KioskBodyPanel extends JPanel {

    public static final int LOGICAL_WIDTH = 1160;
    public static final int LOGICAL_HEIGHT = 900;

    private final Image logo;
    private boolean blinkOn = true;
    private double viewScale = 1.0;
    private double viewOffsetX;
    private double viewOffsetY;

    private boolean dispensing;
    private float dispenseProgress;
    private Timer dispenseTimer;

    public KioskBodyPanel() {
        setLayout(null);
        setBackground(new Color(20, 22, 24));
        URL url = getClass().getResource("/icons/logo.jpg");
        logo = (url == null) ? null : new ImageIcon(url).getImage();
    }

    public void setViewTransform(double scale, double offsetX, double offsetY) {
        this.viewScale = scale;
        this.viewOffsetX = offsetX;
        this.viewOffsetY = offsetY;
        repaint();
    }

    public void setBlinkOn(boolean blinkOn) {
        this.blinkOn = blinkOn;
        repaint();
    }

    public boolean isBlinkOn() {
        return blinkOn;
    }

    /** Starts the banknotes-emerging-from-cash-slot animation for the given duration. */
    public void startDispensing(int durationMs) {
        if (dispenseTimer != null) {
            dispenseTimer.stop();
        }
        dispensing = true;
        dispenseProgress = 0f;
        long startTime = System.currentTimeMillis();
        final int duration = Math.max(250, durationMs);
        dispenseTimer = new Timer(25, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            dispenseProgress = Math.min(1f, elapsed / (float) duration);
            if (elapsed >= duration) {
                dispenseTimer.stop();
                dispensing = false;
                dispenseProgress = 1f;
            }
            repaint();
        });
        dispenseTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill entire physical window with dark room background (letterbox around kiosk)
        g2.setPaint(new GradientPaint(0, 0, new Color(36, 39, 42), 0, getHeight(), new Color(16, 18, 20)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Draw the kiosk in its fixed logical coordinate space
        g2.translate(viewOffsetX, viewOffsetY);
        g2.scale(viewScale, viewScale);
        int w = LOGICAL_WIDTH;
        int h = LOGICAL_HEIGHT;

        // Room / wall backdrop with side shading
        g2.setPaint(new GradientPaint(0, 0, new Color(74, 78, 82), 0, h, new Color(28, 31, 34)));
        g2.fillRect(0, 0, w, h);
        g2.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 80), 80, 0, new Color(0, 0, 0, 0)));
        g2.fillRect(0, 0, 80, h);
        g2.setPaint(new GradientPaint(w - 80, 0, new Color(0, 0, 0, 0), w, 0, new Color(0, 0, 0, 80)));
        g2.fillRect(w - 80, 0, 80, h);

        // Main silver body
        RoundRectangle2D body = new RoundRectangle2D.Float(8, 8, w - 16, h - 16, 26, 26);
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fill(new RoundRectangle2D.Float(12, 15, w - 16, h - 16, 26, 26));
        g2.setPaint(new GradientPaint(0, 8, new Color(226, 230, 234), 0, h * 0.5f, new Color(176, 182, 188)));
        g2.fill(body);
        g2.setPaint(new GradientPaint(0, h * 0.55f, new Color(255, 255, 255, 0), 0, h - 8,
                new Color(35, 39, 43, 120)));
        g2.fill(body);

        // Brushed-metal streaks
        g2.setStroke(new BasicStroke(1f));
        for (int y = 14; y < h - 12; y += 5) {
            g2.setColor(new Color(255, 255, 255, (y % 10 == 0) ? 17 : 8));
            g2.drawLine(16, y, w - 16, y);
        }
        g2.setStroke(new BasicStroke(2.2f));
        g2.setColor(new Color(255, 255, 255, 140));
        g2.drawRoundRect(9, 9, w - 18, h - 18, 24, 24);
        g2.setColor(new Color(0, 0, 0, 70));
        g2.drawRoundRect(11, 12, w - 22, h - 24, 22, 22);

        // Right-hand hardware door
        RoundRectangle2D door = new RoundRectangle2D.Float(876, 56, 264, 828, 18, 18);
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fill(new RoundRectangle2D.Float(880, 61, 264, 828, 18, 18));
        g2.setPaint(new GradientPaint(0, 56, new Color(206, 211, 216), 0, 884, new Color(142, 149, 156)));
        g2.fill(door);
        g2.setColor(new Color(255, 255, 255, 115));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(door);
        g2.setPaint(new GradientPaint(864, 0, new Color(0, 0, 0, 0), 878, 0, new Color(0, 0, 0, 90)));
        g2.fillRect(864, 60, 14, 824);

        paintHeader(g2);

        // Recessed screen bezel and black glass
        RoundRectangle2D bezel = new RoundRectangle2D.Float(80, 56, 728, 640, 18, 18);
        g2.setColor(new Color(0, 0, 0, 85));
        g2.fill(new RoundRectangle2D.Float(84, 61, 728, 640, 18, 18));
        g2.setPaint(new GradientPaint(0, 56, new Color(214, 219, 224), 0, 696, new Color(138, 145, 152)));
        g2.fill(bezel);
        g2.setColor(new Color(255, 255, 255, 150));
        g2.setStroke(new BasicStroke(1.6f));
        g2.draw(bezel);
        g2.setColor(new Color(40, 45, 50));
        g2.fill(new RoundRectangle2D.Float(84, 60, 720, 632, 14, 14));
        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRoundRect(88, 64, 712, 624, 10, 10);
        g2.setColor(new Color(5, 7, 10));
        g2.fillRect(92, 68, 704, 616);
        g2.setColor(new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(92, 68, 703, 615);

        // Keypad base plate under the screen
        RoundRectangle2D keypadPlate = new RoundRectangle2D.Float(293, 696, 302, 196, 16, 16);
        g2.setColor(new Color(0, 0, 0, 75));
        g2.fill(new RoundRectangle2D.Float(297, 701, 302, 196, 16, 16));
        g2.setPaint(new GradientPaint(0, 696, new Color(148, 154, 160), 0, 892, new Color(86, 92, 99)));
        g2.fill(keypadPlate);
        g2.setColor(new Color(255, 255, 255, 120));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(keypadPlate);
        g2.setColor(new Color(0, 0, 0, 110));
        g2.drawRoundRect(297, 700, 294, 188, 12, 12);

        paintHardware(g2);
        g2.dispose();
    }

    private void paintHeader(Graphics2D g2) {
        if (logo != null) {
            g2.drawImage(logo, 26, 14, 36, 36, null);
        }
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g2.setColor(new Color(255, 255, 255, 145));
        g2.drawString("DEV BANK", 70, 43);
        g2.setColor(new Color(36, 41, 46));
        g2.drawString("DEV BANK", 70, 42);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(new Color(70, 78, 86));
        g2.drawString("ATM  ·  24/7", 186, 42);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String demo = "DEMO SIMULATION · EDUCATIONAL PROJECT";
        g2.setColor(new Color(125, 30, 30));
        g2.drawString(demo, LOGICAL_WIDTH - 32 - g2.getFontMetrics().stringWidth(demo), 42);
    }

    private void paintHardware(Graphics2D g2) {
        // RECEIPT slot
        drawPlate(g2, 913, 88, 190, 32, "RECEIPT");
        drawSlot(g2, 903, 132, 210, 14, 7);

        // CARD reader
        drawPlate(g2, 913, 180, 190, 32, "CARD");
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(901, 224, 214, 134, 14, 14);
        g2.setPaint(new GradientPaint(0, 224, new Color(136, 143, 150), 0, 358, new Color(86, 93, 100)));
        g2.fillRoundRect(903, 226, 210, 130, 14, 14);
        g2.setColor(new Color(255, 255, 255, 90));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(903, 226, 210, 130, 14, 14);

        g2.setColor(new Color(52, 58, 64));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            int cy = 252 + i * 9;
            g2.drawLine(1000, cy + 5, 1008, cy);
            g2.drawLine(1008, cy, 1016, cy + 5);
        }
        drawSlot(g2, 925, 292, 166, 20, 10);

        // CASH dispenser
        drawPlate(g2, 913, 392, 190, 32, "CASH");
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(901, 436, 214, 54, 12, 12);
        g2.setPaint(new GradientPaint(0, 436, new Color(150, 156, 162), 0, 490, new Color(92, 99, 106)));
        g2.fillRoundRect(903, 438, 210, 50, 12, 12);
        g2.setColor(new Color(255, 255, 255, 90));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(903, 438, 210, 50, 12, 12);
        drawSlot(g2, 915, 458, 186, 20, 10);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillRoundRect(920, 462, 176, 5, 5, 5);
        paintDispensingCash(g2);

        // Contactless / scanner pad
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(954, 534, 110, 112, 16, 16);
        g2.setPaint(new GradientPaint(0, 530, new Color(250, 251, 252), 0, 642, new Color(196, 201, 207)));
        g2.fillRoundRect(950, 530, 110, 112, 16, 16);
        g2.setColor(new Color(120, 127, 134));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(950, 530, 110, 112, 16, 16);
        drawLedLine(g2, 982, 1028, 546);

        g2.setColor(new Color(95, 103, 111));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int r = 14; r <= 34; r += 10) {
            g2.drawArc(998 - r, 586 - r, r * 2, r * 2, -45, 90);
        }
        g2.setColor(new Color(95, 103, 111));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 8));
        String label = "CONTACTLESS";
        g2.drawString(label, 1005 - g2.getFontMetrics().stringWidth(label) / 2, 623);

        // Small black slot with blinking status LED
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRoundRect(978, 694, 68, 68, 12, 12);
        g2.setColor(new Color(10, 12, 14));
        g2.fillRoundRect(974, 688, 68, 68, 12, 12);
        g2.setColor(new Color(85, 92, 100));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(974, 688, 68, 68, 12, 12);
        g2.setColor(blinkOn ? new Color(88, 226, 120) : new Color(28, 92, 48));
        g2.fillOval(1003, 717, 10, 10);
    }

    private void paintDispensingCash(Graphics2D g2) {
        if (!dispensing) {
            return;
        }
        Graphics2D glow = (Graphics2D) g2.create();
        glow.setColor(new Color(88, 226, 120, 70));
        glow.setStroke(new BasicStroke(6f));
        glow.drawRoundRect(903, 438, 210, 50, 12, 12);
        glow.dispose();

        int reveal = Math.max(1, (int) (dispenseProgress * 54));
        Graphics2D notes = (Graphics2D) g2.create();
        notes.setClip(910, 474, 186, reveal);
        Color noteFill = new Color(118, 196, 132);
        for (int i = 2; i >= 0; i--) {
            int nx = 928 + i * 7;
            int ny = 477 + i * 6;
            int nw = 176 - i * 14;
            int nh = 28;
            notes.setColor(new Color(0, 0, 0, 65));
            notes.fillRoundRect(nx + 2, ny + 3, nw, nh, 5, 5);
            notes.setColor(noteFill);
            notes.fillRoundRect(nx, ny, nw, nh, 5, 5);
            notes.setColor(new Color(35, 100, 58));
            notes.drawRoundRect(nx, ny, nw, nh, 5, 5);
            notes.setColor(new Color(238, 247, 238));
            notes.fillOval(nx + nw / 2 - 8, ny + 6, 16, 16);
            notes.setColor(new Color(35, 100, 58));
            notes.drawOval(nx + nw / 2 - 8, ny + 6, 16, 16);
        }
        notes.dispose();

        // Redraw slot mouth so notes appear to emerge from inside it
        drawSlot(g2, 915, 458, 186, 16, 8);
    }

    private void drawPlate(Graphics2D g2, int x, int y, int width, int height, String text) {
        g2.setColor(new Color(0, 0, 0, 55));
        g2.fillRoundRect(x + 2, y + 3, width, height, 6, 6);
        g2.setPaint(new GradientPaint(0, y, new Color(65, 72, 79), 0, y + height, new Color(35, 40, 45)));
        g2.fillRoundRect(x, y, width, height, 6, 6);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, width, height, 6, 6);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(235, 240, 244));
        g2.drawString(text, x + (width - fm.stringWidth(text)) / 2, y + 20);
        drawLedLine(g2, x + 8, x + width - 8, y + height - 5);
    }

    private void drawLedLine(Graphics2D g2, int x1, int x2, int y) {
        g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(72, 230, 110, 70));
        g2.drawLine(x1, y, x2, y);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(80, 245, 120));
        g2.drawLine(x1, y, x2, y);
    }

    private void drawSlot(Graphics2D g2, int x, int y, int width, int height, int arc) {
        g2.setColor(new Color(4, 6, 8));
        g2.fillRoundRect(x, y, width, height, arc, arc);
        g2.setColor(new Color(155, 162, 170));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, width, height, arc, arc);
    }
}
