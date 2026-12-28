package prog.ui;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;

/** Two-step close account flow: verify PIN, then confirm permanent deletion. */
public class CloseAccountScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JPanel step1 = new JPanel(null);
    private final JPanel step2 = new JPanel(null);
    private final JPasswordField pinField = new JPasswordField();
    private int step = 1;

    public CloseAccountScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("CLOSE ACCOUNT", "Permanently delete your account and all its transactions");

        step1.setOpaque(false);
        step1.setBounds(0, 90, 704, 430);

        JLabel warning = new JLabel(
                "<html><center>Closing your account is permanent.<br>"
                        + "Your balance and transaction history will be deleted.</center></html>",
                SwingConstants.CENTER);
        warning.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        warning.setForeground(Theme.TEXT);
        warning.setBounds(32, 26, 640, 56);
        step1.add(warning);

        JLabel pinLabel = new JLabel("ENTER YOUR PIN TO CONTINUE", SwingConstants.CENTER);
        pinLabel.setFont(Theme.LABEL);
        pinLabel.setForeground(Theme.GOLD);
        pinLabel.setBounds(190, 108, 324, 20);
        step1.add(pinLabel);

        pinField.setBounds(190, 132, 324, 48);
        Theme.stylePassword(pinField);
        Theme.restrictDigits(pinField, 4);
        pinField.setFont(new Font("Segoe UI", Font.BOLD, 22));
        pinField.addActionListener(e -> verifyPin());
        step1.add(pinField);

        KioskButton cancelButton = new KioskButton("CANCEL", KioskButton.Style.ACTION);
        cancelButton.setBounds(190, 218, 150, 44);
        cancelButton.addActionListener(e -> onCancel());
        step1.add(cancelButton);

        KioskButton verifyButton = new KioskButton("VERIFY PIN", KioskButton.Style.SUCCESS);
        verifyButton.setBounds(364, 218, 150, 44);
        verifyButton.addActionListener(e -> verifyPin());
        step1.add(verifyButton);
        add(step1);

        step2.setOpaque(false);
        step2.setBounds(0, 90, 704, 430);
        step2.setVisible(false);

        JLabel confirmWarning = new JLabel(
                "<html><center>This action cannot be undone.<br>"
                        + "Are you sure you want to close your account?</center></html>",
                SwingConstants.CENTER);
        confirmWarning.setFont(new Font("Segoe UI", Font.BOLD, 17));
        confirmWarning.setForeground(Theme.WARN);
        confirmWarning.setBounds(32, 50, 640, 64);
        step2.add(confirmWarning);

        KioskButton closeButton = new KioskButton("CLOSE ACCOUNT PERMANENTLY", KioskButton.Style.DANGER);
        closeButton.setBounds(190, 160, 324, 50);
        closeButton.addActionListener(e -> closeAccount());
        step2.add(closeButton);

        KioskButton backButton = new KioskButton("GO BACK", KioskButton.Style.ACTION);
        backButton.setBounds(190, 224, 324, 44);
        backButton.addActionListener(e -> onCancel());
        step2.add(backButton);
        add(step2);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "CANCEL"},
                new String[]{"VERIFY", "", "", ""});
        SwingUtilities.invokeLater(pinField::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        if (step == 1) {
            verifyPin();
        } else {
            closeAccount();
        }
    }

    @Override
    public void onCancel() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }

    @Override
    public void onKeypadDigit(char digit) {
        if (step == 1) {
            pinField.requestFocusInWindow();
            pinField.replaceSelection(String.valueOf(digit));
        }
    }

    @Override
    public void onFunctionKey(int index) {
        if (step == 1) {
            if (index == 3) {
                onCancel();
            } else if (index == 4) {
                verifyPin();
            }
        } else {
            if (index == 3) {
                onCancel();
            } else if (index == 4) {
                closeAccount();
            }
        }
    }

    private void verifyPin() {
        String pin = new String(pinField.getPassword());
        try {
            if (pin.length() != 4) {
                throw new AtmException("Please enter your 4-digit PIN");
            }
            service.verifyPin(account, pin);
            pinField.setText("");
            clearStatus();
            step = 2;
            step1.setVisible(false);
            step2.setVisible(true);
            kiosk.setSideButtons(
                    new String[]{"", "", "", "GO BACK"},
                    new String[]{"CLOSE", "", "", ""});
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            pinField.setText("");
            pinField.requestFocusInWindow();
        }
    }

    private void closeAccount() {
        try {
            service.closeAccount(account);
            kiosk.showProcessing("Closing your account...", 900,
                    () -> kiosk.showScreen(new LoginScreen(kiosk)));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
        }
    }
}
