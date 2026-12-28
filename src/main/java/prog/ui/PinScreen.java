package prog.ui;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** PIN change screen with 4-digit validation and masked fields. */
public class PinScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JPasswordField newPinField = new JPasswordField();
    private final JPasswordField confirmPinField = new JPasswordField();

    public PinScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("PIN CHANGE", "Choose a new 4-digit PIN and re-enter it to confirm");

        addFieldLabel("NEW PIN", 190, 126, 324);
        newPinField.setBounds(190, 148, 324, 48);
        Theme.stylePassword(newPinField);
        Theme.restrictDigits(newPinField, 4);
        newPinField.setFont(new Font("Segoe UI", Font.BOLD, 22));
        newPinField.addActionListener(e -> confirmPinField.requestFocusInWindow());
        add(newPinField);

        addFieldLabel("RE-ENTER NEW PIN", 190, 200, 324);
        confirmPinField.setBounds(190, 222, 324, 48);
        Theme.stylePassword(confirmPinField);
        Theme.restrictDigits(confirmPinField, 4);
        confirmPinField.setFont(new Font("Segoe UI", Font.BOLD, 22));
        confirmPinField.addActionListener(e -> submit());
        add(confirmPinField);

        JLabel note = new JLabel("PIN must be exactly 4 digits. Never share it with anyone.", SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(Theme.MUTED);
        note.setBounds(150, 288, 404, 20);
        add(note);

        KioskButton backButton = new KioskButton("BACK", KioskButton.Style.ACTION);
        backButton.setBounds(190, 334, 150, 48);
        backButton.addActionListener(e -> goBack());
        add(backButton);

        KioskButton changeButton = new KioskButton("CHANGE PIN", KioskButton.Style.SUCCESS);
        changeButton.setBounds(364, 334, 150, 48);
        changeButton.addActionListener(e -> submit());
        add(changeButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"CHANGE", "", "", ""});
        SwingUtilities.invokeLater(newPinField::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        submit();
    }

    @Override
    public void onCancel() {
        goBack();
    }

    @Override
    public void onKeypadDigit(char digit) {
        if (!newPinField.hasFocus() && !confirmPinField.hasFocus()) {
            if (newPinField.getPassword().length < 4) {
                newPinField.requestFocusInWindow();
                newPinField.replaceSelection(String.valueOf(digit));
            } else {
                confirmPinField.requestFocusInWindow();
                confirmPinField.replaceSelection(String.valueOf(digit));
            }
        }
    }

    @Override
    public void onFunctionKey(int index) {
        if (index == 3) {
            goBack();
        } else if (index == 4) {
            submit();
        }
    }

    private void goBack() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }

    private void submit() {
        String newPin = new String(newPinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());
        try {
            ValidationUtil.validatePin(newPin);
            if (!newPin.equals(confirmPin)) {
                throw new AtmException("Entered PIN does not match");
            }
            service.changePin(account, newPin);
            clearStatus();
            newPinField.setText("");
            confirmPinField.setText("");
            kiosk.showProcessing("Updating your PIN...", 700, () ->
                    kiosk.showScreen(new SuccessScreen(kiosk, account,
                            "PIN CHANGED", "Your new PIN is now active",
                            new String[]{
                                    "Your ATM PIN was updated successfully.",
                                    "Use your new PIN from the next login."
                            })));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            confirmPinField.setText("");
            confirmPinField.requestFocusInWindow();
        }
    }
}
