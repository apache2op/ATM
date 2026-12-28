package prog.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Resizable ATM kiosk window (native minimize / maximize / close title bar).
 * The 1160x900 logical kiosk artwork scales uniformly inside the window while
 * keeping all controls interactive. Opens maximized by default.
 */
public class AtmKiosk extends JFrame {

    private final ScreenHost screenHost = new ScreenHost();
    private final KioskBodyPanel body = new KioskBodyPanel();
    private final KioskButton[] sideButtons = new KioskButton[8];
    private final List<Component> scalableComponents = new ArrayList<>();

    public AtmKiosk() {
        super("Dev Bank ATM - Demo Simulation");
        setResizable(true);
        setMinimumSize(new Dimension(920, 700));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(body);

        screenHost.setBounds(92, 68, ScreenHost.WIDTH, ScreenHost.HEIGHT);
        body.add(screenHost);

        buildSideButtons();
        buildKeypad();
        installKeyBindings();
        setSideButtons(new String[]{"", "", "", ""}, new String[]{"", "", "", ""});

        URL iconUrl = getClass().getResource("/icons/logo.jpg");
        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }
        setSize(KioskBodyPanel.LOGICAL_WIDTH, KioskBodyPanel.LOGICAL_HEIGHT);
        centerOnScreen();

        body.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyScale();
            }
        });
        startClockAndLed();
    }

    private void centerOnScreen() {
        GraphicsConfiguration config = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        Rectangle screenBounds = config.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(config);
        int usableWidth = screenBounds.width - insets.left - insets.right;
        int usableHeight = screenBounds.height - insets.top - insets.bottom;
        int x = screenBounds.x + insets.left
                + Math.max(0, (usableWidth - KioskBodyPanel.LOGICAL_WIDTH) / 2);
        int y = screenBounds.y + insets.top
                + Math.max(0, (usableHeight - KioskBodyPanel.LOGICAL_HEIGHT) / 2);
        setLocation(x, y);
    }

    /** Applies the uniform scale factor from logical 1160x900 design to current window size. */
    private void applyScale() {
        int width = body.getWidth();
        int height = body.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.min(width / (double) KioskBodyPanel.LOGICAL_WIDTH,
                height / (double) KioskBodyPanel.LOGICAL_HEIGHT);
        double offsetX = (width - KioskBodyPanel.LOGICAL_WIDTH * scale) / 2.0;
        double offsetY = (height - KioskBodyPanel.LOGICAL_HEIGHT * scale) / 2.0;

        body.setViewTransform(scale, offsetX, offsetY);
        screenHost.setBounds(
                (int) Math.round(offsetX + 92 * scale),
                (int) Math.round(offsetY + 68 * scale),
                Math.max(1, (int) Math.round(ScreenHost.WIDTH * scale)),
                Math.max(1, (int) Math.round(ScreenHost.HEIGHT * scale)));
        for (Component component : scalableComponents) {
            UiScaler.apply(component, scale, offsetX, offsetY);
        }
        screenHost.refreshLayout();
        body.revalidate();
        body.repaint();
    }

    /** Shows the kiosk maximized (full screen) and opens the login screen. */
    public void start() {
        applyScale();
        showScreen(new LoginScreen(this));
        setVisible(true);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        SwingUtilities.invokeLater(this::applyScale);
    }

    public void showScreen(BaseScreen screen) {
        screenHost.showScreen(screen);
    }

    public void showProcessing(String message, int durationMs, Runnable onDone) {
        if (message != null) {
            if (message.startsWith("Dispensing cash")) {
                body.startDispensing(durationMs);
                SoundPlayer.playCashDispense(durationMs);
            } else if (message.startsWith("Counting")) {
                SoundPlayer.playDepositCount(durationMs);
            } else {
                SoundPlayer.playBeep();
            }
        }
        screenHost.showProcessing(message, durationMs, onDone);
    }

    public void setSideButtons(String[] leftLabels, String[] rightLabels) {
        for (int i = 0; i < 4; i++) {
            setSideButton(i, leftLabels[i]);
            setSideButton(i + 4, rightLabels[i]);
        }
    }

    private void setSideButton(int index, String label) {
        KioskButton button = sideButtons[index];
        String text = (label == null) ? "" : label;
        button.setText(text);
        button.setEnabled(!text.isEmpty());
    }

    private void buildSideButtons() {
        for (int i = 0; i < 4; i++) {
            final int leftIndex = i;
            KioskButton left = new KioskButton("", KioskButton.Style.SIDE);
            left.setBounds(22, 183 + i * 86, 52, 54);
            left.addActionListener(e -> handleFunctionKey(leftIndex));
            body.add(left);
            scalableComponents.add(left);
            sideButtons[leftIndex] = left;

            final int rightIndex = i + 4;
            KioskButton right = new KioskButton("", KioskButton.Style.SIDE);
            right.setBounds(814, 183 + i * 86, 52, 54);
            right.addActionListener(e -> handleFunctionKey(rightIndex));
            body.add(right);
            scalableComponents.add(right);
            sideButtons[rightIndex] = right;
        }
    }

    private void buildKeypad() {
        int[] columnX = {309, 371, 433, 495};
        int[] columnWidth = {56, 56, 56, 84};
        int[] rowY = {708, 753, 798, 843};
        int rowHeight = 40;

        String[][] labels = {
                {"1", "2", "3", "CANCEL"},
                {"4", "5", "6", "CLEAR"},
                {"7", "8", "9", "ENTER"},
                {"*", "0", "#", ""}
        };

        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                String label = labels[row][col];
                KioskButton button;
                if (label.isEmpty()) {
                    button = new KioskButton("", KioskButton.Style.KEY);
                    button.setEnabled(false);
                } else if (col == 3) {
                    if ("CANCEL".equals(label)) {
                        button = new KioskButton(label, KioskButton.Style.DANGER);
                        button.addActionListener(e -> handleCancel());
                    } else if ("CLEAR".equals(label)) {
                        button = new KioskButton(label, KioskButton.Style.WARN);
                        button.addActionListener(e -> handleClear());
                    } else {
                        button = new KioskButton(label, KioskButton.Style.SUCCESS);
                        button.addActionListener(e -> handleEnter());
                    }
                } else if ("*".equals(label)) {
                    button = new KioskButton(label, KioskButton.Style.KEY);
                    button.addActionListener(e -> handleBackspace());
                } else if ("#".equals(label)) {
                    button = new KioskButton(label, KioskButton.Style.KEY);
                    button.addActionListener(e -> handleEnter());
                } else {
                    button = new KioskButton(label, KioskButton.Style.KEY);
                    final char digit = label.charAt(0);
                    button.addActionListener(e -> handleDigit(digit));
                }
                button.setBounds(columnX[col], rowY[row], columnWidth[col], rowHeight);
                body.add(button);
                scalableComponents.add(button);
            }
        }
    }

    private void installKeyBindings() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        actionMap.put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCancel();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter");
        actionMap.put("enter", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleEnter();
            }
        });

        for (int i = 0; i < 8; i++) {
            final int index = i;
            String key = "side" + i;
            inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1 + i, 0), key);
            actionMap.put(key, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleFunctionKey(index);
                }
            });
        }
    }

    private void startClockAndLed() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH);
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.ENGLISH);
        Runnable updateClock = () -> {
            Date now = new Date();
            screenHost.setClockText(dateFormat.format(now), timeFormat.format(now));
        };
        updateClock.run();
        new Timer(1000, e -> updateClock.run()).start();
        new Timer(550, e -> body.setBlinkOn(!body.isBlinkOn())).start();
    }

    private void handleDigit(char digit) {
        if (screenHost.isBusy()) {
            return;
        }
        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focus instanceof JTextField) {
            ((JTextField) focus).replaceSelection(String.valueOf(digit));
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onKeypadDigit(digit);
        }
    }

    private void handleBackspace() {
        if (screenHost.isBusy()) {
            return;
        }
        Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if (focus instanceof JTextField) {
            JTextField field = (JTextField) focus;
            String text = field.getText();
            if (!text.isEmpty()) {
                field.setText(text.substring(0, text.length() - 1));
            }
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onClear();
        }
    }

    private void handleClear() {
        if (screenHost.isBusy()) {
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onClear();
        }
    }

    private void handleCancel() {
        if (screenHost.isBusy()) {
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onCancel();
        }
    }

    private void handleEnter() {
        if (screenHost.isBusy()) {
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onEnter();
        }
    }

    private void handleFunctionKey(int index) {
        if (screenHost.isBusy() || !sideButtons[index].isEnabled()) {
            return;
        }
        BaseScreen screen = screenHost.getCurrentScreen();
        if (screen != null) {
            screen.onFunctionKey(index);
        }
    }
}
