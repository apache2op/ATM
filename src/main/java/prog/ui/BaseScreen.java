package prog.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Abstract parent of every ATM screen.
 *
 * OOP - Abstraction + Inheritance: all screens share the ATM background, header,
 * status line and input handling by extending this class.
 */
public abstract class BaseScreen extends JPanel {

    protected final AtmKiosk kiosk;
    protected final JLabel statusLabel;

    protected BaseScreen(AtmKiosk kiosk) {
        this.kiosk = kiosk;
        setLayout(null);
        setOpaque(true);
        setBackground(Theme.SCREEN_TOP);

        statusLabel = new JLabel("");
        statusLabel.setFont(Theme.BODY_BOLD);
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setBounds(32, 528, 640, 28);
        add(statusLabel);
    }

    /** Called every time this screen becomes visible. */
    public void onShown() {
    }

    /** Keypad digit when no text field has keyboard focus. */
    public void onKeypadDigit(char digit) {
    }

    /** On-screen ENTER key / keyboard Enter. */
    public void onEnter() {
    }

    /** On-screen CLEAR key. */
    public void onClear() {
        clearFocusedField();
    }

    /** On-screen CANCEL key / Esc key. */
    public void onCancel() {
    }

    /** Physical side buttons: 0-3 left top-to-bottom, 4-7 right top-to-bottom. */
    public void onFunctionKey(int index) {
    }

    protected void addHeader(String title, String subtitle) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setBounds(32, 12, 640, 38);
        add(titleLabel);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.SUBTITLE);
        subtitleLabel.setForeground(Theme.MUTED);
        subtitleLabel.setBounds(32, 50, 640, 24);
        add(subtitleLabel);
    }

    protected void addFieldLabel(String text, int x, int y, int width) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.LABEL);
        label.setForeground(Theme.GOLD);
        label.setBounds(x, y, width, 20);
        add(label);
    }

    protected void setStatus(String message, boolean error) {
        statusLabel.setText(message == null ? "" : message);
        statusLabel.setForeground(error ? Theme.DANGER : Theme.SUCCESS);
        if (error && message != null && !message.isEmpty()) {
            SoundPlayer.playError();
        }
    }

    protected void clearStatus() {
        statusLabel.setText("");
    }

    protected void clearFocusedField() {
        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focus instanceof JTextField) {
            ((JTextField) focus).setText("");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        double scale = getWidth() / 704.0;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.scale(scale, scale);
        int logicalWidth = 704;
        int logicalHeight = 616;

        g2.setPaint(new GradientPaint(0, 0, Theme.SCREEN_TOP, 0, logicalHeight, Theme.SCREEN_BOTTOM));
        g2.fillRect(0, 0, logicalWidth, logicalHeight);

        g2.setColor(new Color(255, 255, 255, 28));
        g2.drawLine(32, 84, logicalWidth - 32, 84);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(255, 255, 255, 110));
        String hint = "Keypad / keyboard   •   ENTER = Confirm   •   CLEAR = Clear   •   CANCEL = Back   •   F1-F8 = Side buttons";
        int width = g2.getFontMetrics().stringWidth(hint);
        g2.drawString(hint, (logicalWidth - width) / 2, logicalHeight - 10);
        g2.dispose();
    }
}
