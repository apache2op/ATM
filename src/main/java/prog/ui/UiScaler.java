package prog.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Rectangle;
import javax.swing.JComponent;

/**
 * Scales the absolute-positioned Swing component trees when the kiosk window is resized.
 * Each component's original logical bounds/font are stored once as client properties,
 * then recalculated from the current uniform scale factor.
 */
final class UiScaler {

    private static final String BASE_BOUNDS = "atm.baseBounds";
    private static final String BASE_FONT = "atm.baseFont";

    private UiScaler() {
        // utility class - never created
    }

    static void apply(Component component, double scale, double offsetX, double offsetY) {
        if (!(component instanceof JComponent)) {
            return;
        }
        JComponent jc = (JComponent) component;

        Rectangle baseBounds;
        Object storedBounds = jc.getClientProperty(BASE_BOUNDS);
        if (storedBounds instanceof Rectangle) {
            baseBounds = (Rectangle) storedBounds;
        } else {
            baseBounds = jc.getBounds();
            jc.putClientProperty(BASE_BOUNDS, baseBounds);
        }
        jc.setBounds(
                (int) Math.round(offsetX + baseBounds.x * scale),
                (int) Math.round(offsetY + baseBounds.y * scale),
                Math.max(1, (int) Math.round(baseBounds.width * scale)),
                Math.max(1, (int) Math.round(baseBounds.height * scale)));

        Font baseFont;
        Object storedFont = jc.getClientProperty(BASE_FONT);
        if (storedFont instanceof Font) {
            baseFont = (Font) storedFont;
        } else {
            baseFont = jc.getFont();
            if (baseFont != null) {
                jc.putClientProperty(BASE_FONT, baseFont);
            }
        }
        if (baseFont != null) {
            jc.setFont(baseFont.deriveFont((float) (baseFont.getSize2D() * scale)));
        }

        if (jc instanceof Container) {
            Container container = (Container) jc;
            // Only scale our own absolute-layout containers; skip JDateChooser/JComboBox internals.
            if (container.getLayout() == null) {
                for (Component child : container.getComponents()) {
                    apply(child, scale, 0, 0);
                }
            }
        }
    }

    static void applyChildren(Container root, double scale) {
        for (Component child : root.getComponents()) {
            apply(child, scale, 0, 0);
        }
    }
}
