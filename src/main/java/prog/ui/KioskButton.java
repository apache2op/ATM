package prog.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.Timer;

/**
 * Custom-painted button used for the ATM keypad, side buttons and menu options.
 * Uses a metallic silver look for physical keys and colored keypad action keys.
 */
public class KioskButton extends JButton {

    public enum Style { KEY, ACTION, SUCCESS, DANGER, WARN, SIDE, MENU, MENU_ALT, AMOUNT }

    private final Style style;
    private boolean hover;
    private boolean flash;

    public KioskButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(fontFor(style));
        setForeground(foregroundFor(style));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
        addActionListener(e -> {
            triggerFlash();
            SoundPlayer.playClick();
        });
    }

    private void triggerFlash() {
        flash = true;
        repaint();
        Timer timer = new Timer(140, e -> {
            flash = false;
            repaint();
            ((Timer) e.getSource()).stop();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static Font fontFor(Style style) {
        switch (style) {
            case KEY:
                return new Font("Segoe UI", Font.BOLD, 19);
            case SIDE:
                return new Font("Segoe UI", Font.BOLD, 8);
            case MENU:
            case MENU_ALT:
                return new Font("Segoe UI", Font.BOLD, 17);
            case AMOUNT:
                return new Font("Segoe UI", Font.BOLD, 20);
            default:
                return new Font("Segoe UI", Font.BOLD, 13);
        }
    }

    private static Color foregroundFor(Style style) {
        switch (style) {
            case KEY:
            case SIDE:
                return new Color(20, 23, 27);
            case SUCCESS:
            case DANGER:
            case WARN:
                return new Color(18, 16, 12);
            default:
                return Color.WHITE;
        }
    }

    private static boolean isLightStyle(Style style) {
        return style == Style.KEY || style == Style.SIDE || style == Style.SUCCESS
                || style == Style.DANGER || style == Style.WARN;
    }

    private static Color topColor(Style style) {
        switch (style) {
            case KEY:
                return new Color(238, 240, 243);
            case SIDE:
                return new Color(229, 232, 235);
            case ACTION:
                return new Color(72, 97, 122);
            case SUCCESS:
                return new Color(126, 230, 143);
            case DANGER:
                return new Color(255, 107, 107);
            case WARN:
                return new Color(255, 224, 102);
            case MENU:
                return new Color(29, 66, 89);
            case MENU_ALT:
                return new Color(36, 68, 92);
            default:
                return new Color(59, 86, 111);
        }
    }

    private static Color bottomColor(Style style) {
        switch (style) {
            case KEY:
                return new Color(178, 184, 190);
            case SIDE:
                return new Color(163, 170, 177);
            case ACTION:
                return new Color(38, 57, 76);
            case SUCCESS:
                return new Color(52, 185, 84);
            case DANGER:
                return new Color(207, 46, 46);
            case WARN:
                return new Color(224, 174, 0);
            case MENU:
                return new Color(16, 36, 51);
            case MENU_ALT:
                return new Color(19, 44, 61);
            default:
                return new Color(34, 55, 75);
        }
    }

    private static Color brighten(Color color, float factor) {
        int r = Math.min(255, Math.round(color.getRed() * factor));
        int g = Math.min(255, Math.round(color.getGreen() * factor));
        int b = Math.min(255, Math.round(color.getBlue() * factor));
        return new Color(r, g, b);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = (style == Style.SIDE) ? 8 : 10;
        boolean light = isLightStyle(style);

        Color top = topColor(style);
        Color bottom = bottomColor(style);
        if (!isEnabled()) {
            top = new Color(130, 137, 144);
            bottom = new Color(95, 101, 108);
        } else {
            float factor = 1f;
            if (getModel().isPressed()) {
                factor = 1.18f;
            } else if (hover) {
                factor = 1.08f;
            }
            if (flash) {
                factor = 1.25f;
            }
            top = brighten(top, factor);
            bottom = brighten(bottom, factor);
        }

        // Drop shadow
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fillRoundRect(2, 4, w - 4, h - 4, arc, arc);

        // Key face gradient
        g2.setPaint(new GradientPaint(0, 2, top, 0, h - 3, bottom));
        g2.fillRoundRect(2, 2, w - 4, h - 5, arc, arc);

        // Top highlight and bottom shade for a raised plastic/metal-key look
        g2.setColor(new Color(255, 255, 255, light ? 150 : 45));
        g2.fillRoundRect(4, 3, w - 8, Math.max(5, h / 4), arc, arc);
        g2.setColor(new Color(0, 0, 0, light ? 40 : 65));
        g2.drawLine(5, h - 4, w - 6, h - 4);

        g2.setColor(light ? new Color(55, 62, 70, 150) : new Color(255, 255, 255, 55));
        g2.drawRoundRect(2, 2, w - 5, h - 5, arc, arc);

        boolean leftAligned = (style == Style.MENU || style == Style.MENU_ALT);
        if (leftAligned) {
            g2.setColor(style == Style.MENU_ALT ? new Color(120, 180, 240) : Theme.GOLD);
            g2.fillRoundRect(8, 12, 4, h - 26, 4, 4);
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String[] lines = getText().split("\n");
        int lineHeight = fm.getHeight();
        int y = (h - (lines.length * lineHeight)) / 2 + fm.getAscent() - 1;
        for (String line : lines) {
            int x = leftAligned ? 24 : (w - fm.stringWidth(line)) / 2;
            if (!light) {
                g2.setColor(new Color(0, 0, 0, 120));
                g2.drawString(line, x + 1, y + 1);
            }
            g2.setColor(isEnabled() ? getForeground() : new Color(95, 100, 106));
            g2.drawString(line, x, y);
            y += lineHeight;
        }
        g2.dispose();
    }
}
