package prog.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Dark rounded panel used behind amounts and account details on ATM screens. */
public class PanelCard extends JPanel {

    public PanelCard() {
        setOpaque(false);
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillRoundRect(5, 7, getWidth() - 8, getHeight() - 10, 18, 18);
        g2.setColor(new Color(16, 22, 29, 235));
        g2.fillRoundRect(2, 2, getWidth() - 8, getHeight() - 10, 18, 18);
        g2.setColor(new Color(110, 126, 142, 150));
        g2.drawRoundRect(2, 2, getWidth() - 8, getHeight() - 10, 18, 18);
        g2.dispose();
    }
}
