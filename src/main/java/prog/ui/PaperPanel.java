package prog.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Paper-like panel used for the account slip and mini statement receipt. */
public class PaperPanel extends JPanel {

    public PaperPanel() {
        setOpaque(false);
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        paintPaper(g2, getWidth(), getHeight());
        g2.dispose();
    }

    protected void paintPaper(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(6, 9, width - 8, height - 12, 8, 8);
        g2.setColor(Theme.PAPER);
        g2.fillRoundRect(2, 2, width - 10, height - 12, 8, 8);
    }
}
