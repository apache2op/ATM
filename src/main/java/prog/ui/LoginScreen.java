package prog.ui;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;

/** Welcome / login screen with card number, PIN and on-screen keypad support. */
public class LoginScreen extends BaseScreen {

    private final AtmService service = new AtmService();
    private final JTextField cardField = new JTextField();
    private final JPasswordField pinField = new JPasswordField();

    public LoginScreen(AtmKiosk kiosk) {
        super(kiosk);
        addHeader("WELCOME TO DEV BANK ATM", "Enter your 16-digit Card Number and 4-digit PIN");

        addFieldLabel("CARD NUMBER", 190, 118, 324);
        cardField.setBounds(190, 140, 324, 48);
        Theme.styleField(cardField);
        Theme.restrictDigits(cardField, 16);
        cardField.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(cardField);

        addFieldLabel("PIN", 190, 208, 324);
        pinField.setBounds(190, 230, 324, 48);
        Theme.stylePassword(pinField);
        Theme.restrictDigits(pinField, 4);
        pinField.setFont(new Font("Segoe UI", Font.BOLD, 22));
        add(pinField);

        JLabel hint = new JLabel("Demo card: 5040936000000001   ·   PIN: 1234", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(Theme.MUTED);
        hint.setBounds(150, 294, 404, 20);
        add(hint);

        KioskButton clearButton = new KioskButton("CLEAR", KioskButton.Style.WARN);
        clearButton.setBounds(190, 334, 150, 46);
        clearButton.addActionListener(e -> onClear());
        add(clearButton);

        KioskButton signInButton = new KioskButton("SIGN IN", KioskButton.Style.SUCCESS);
        signInButton.setBounds(364, 334, 150, 46);
        signInButton.addActionListener(e -> attemptLogin());
        add(signInButton);

        KioskButton signUpButton = new KioskButton("NEW ACCOUNT / SIGN UP", KioskButton.Style.ACTION);
        signUpButton.setBounds(190, 392, 324, 46);
        signUpButton.addActionListener(e -> openSignup());
        add(signUpButton);

        cardField.addActionListener(e -> pinField.requestFocusInWindow());
        pinField.addActionListener(e -> attemptLogin());
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"CLEAR", "", "", "CANCEL"},
                new String[]{"SIGN IN", "", "", "SIGN UP"});
        SwingUtilities.invokeLater(cardField::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        if (cardField.getText().trim().length() < 16) {
            setStatus("Please enter a 16-digit Card Number", true);
            cardField.requestFocusInWindow();
        } else if (pinField.getPassword().length != 4) {
            setStatus("Please enter your 4-digit PIN", true);
            pinField.requestFocusInWindow();
        } else {
            attemptLogin();
        }
    }

    @Override
    public void onClear() {
        if (cardField.hasFocus()) {
            cardField.setText("");
        } else {
            pinField.setText("");
        }
        setStatus("Input cleared", false);
    }

    @Override
    public void onCancel() {
        cardField.setText("");
        pinField.setText("");
        clearStatus();
        cardField.requestFocusInWindow();
    }

    @Override
    public void onKeypadDigit(char digit) {
        cardField.requestFocusInWindow();
        cardField.replaceSelection(String.valueOf(digit));
    }

    @Override
    public void onFunctionKey(int index) {
        switch (index) {
            case 0:
                onClear();
                break;
            case 3:
                onCancel();
                break;
            case 4:
                attemptLogin();
                break;
            case 7:
                openSignup();
                break;
            default:
                break;
        }
    }

    private void openSignup() {
        clearStatus();
        kiosk.showScreen(new SignupScreen(kiosk, null));
    }

    private void attemptLogin() {
        String cardNumber = cardField.getText().trim();
        String pin = new String(pinField.getPassword());
        if (cardNumber.length() < 16) {
            setStatus("Please enter a 16-digit Card Number", true);
            cardField.requestFocusInWindow();
            return;
        }
        if (pin.length() != 4) {
            setStatus("Please enter your 4-digit PIN", true);
            pinField.requestFocusInWindow();
            return;
        }

        Account account;
        try {
            account = service.login(cardNumber, pin);
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            pinField.setText("");
            pinField.requestFocusInWindow();
            return;
        }

        clearStatus();
        pinField.setText("");
        kiosk.showProcessing("Verifying card & PIN...", 700,
                () -> kiosk.showScreen(new MenuScreen(kiosk, account)));
    }
}
