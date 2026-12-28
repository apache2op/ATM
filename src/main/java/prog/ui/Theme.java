package prog.ui;

import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Colours, fonts and small Swing styling helpers shared by all screens. */
public final class Theme {

    public static final Color SCREEN_TOP = new Color(6, 8, 11);
    public static final Color SCREEN_BOTTOM = new Color(12, 17, 23);
    public static final Color FIELD_BG = new Color(15, 21, 28);
    public static final Color FIELD_BORDER = new Color(96, 110, 124);
    public static final Color GOLD = new Color(88, 226, 120);
    public static final Color TEXT = new Color(238, 242, 246);
    public static final Color MUTED = new Color(154, 168, 182);
    public static final Color SUCCESS = new Color(34, 197, 94);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color WARN = new Color(245, 158, 11);
    public static final Color PAPER = new Color(247, 243, 232);
    public static final Color INK = new Color(17, 24, 39);

    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 27);
    public static final Font SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font INPUT = new Font("Segoe UI", Font.PLAIN, 17);
    public static final Font INPUT_LARGE = new Font("Segoe UI", Font.BOLD, 28);

    private Theme() {
        // utility class - never created
    }

    public static void styleField(JTextField field) {
        field.setFont(INPUT);
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT);
        field.setCaretColor(GOLD);
        field.setSelectionColor(new Color(52, 104, 160));
        field.setSelectedTextColor(Color.WHITE);
        field.setBorder(fieldBorder(false));
        field.setOpaque(true);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(true));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(false));
            }
        });
    }

    public static void stylePassword(JPasswordField field) {
        styleField(field);
        field.setEchoChar('\u25CF'); // filled dot
    }

    /** Allows only digits and limits the field length (used for card no, PIN and amounts). */
    public static void restrictDigits(JTextField field, int maxLength) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                    throws BadLocationException {
                replace(fb, offset, 0, string, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String before = current.substring(0, offset);
                String after = current.substring(offset + length);
                String digits = (text == null) ? "" : text.replaceAll("[^0-9]", "");
                String result = before + digits + after;
                if (result.length() <= maxLength) {
                    fb.replace(0, current.length(), result, attrs);
                }
            }
        });
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setUI(new BasicComboBoxUI());
        combo.setBackground(FIELD_BG);
        combo.setForeground(TEXT);
        combo.setFont(BODY);
        combo.setBorder(BorderFactory.createLineBorder(FIELD_BORDER));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index,
                        isSelected, cellHasFocus);
                label.setBackground(isSelected ? new Color(45, 82, 120) : FIELD_BG);
                label.setForeground(Color.WHITE);
                label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return label;
            }
        });
    }

    public static void styleDateChooser(JDateChooser chooser) {
        chooser.setBackground(FIELD_BG);
        chooser.setForeground(TEXT);
        chooser.setFont(BODY);
        chooser.setBorder(BorderFactory.createLineBorder(FIELD_BORDER));
        chooser.setDateFormatString("dd/MM/yyyy");
        Component editor = chooser.getDateEditor().getUiComponent();
        if (editor instanceof JTextField) {
            JTextField field = (JTextField) editor;
            field.setBackground(FIELD_BG);
            field.setForeground(TEXT);
            field.setCaretColor(GOLD);
            field.setFont(BODY);
            field.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));
        }
    }

    public static void styleRadio(JRadioButton radio) {
        radio.setOpaque(false);
        radio.setForeground(TEXT);
        radio.setFont(BODY);
        radio.setFocusPainted(false);
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setOpaque(false);
        checkBox.setForeground(TEXT);
        checkBox.setFont(BODY);
        checkBox.setFocusPainted(false);
    }

    private static Border fieldBorder(boolean focused) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focused ? GOLD : FIELD_BORDER, focused ? 2 : 1),
                BorderFactory.createEmptyBorder(5, 9, 5, 9));
    }
}
