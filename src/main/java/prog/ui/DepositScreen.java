package prog.ui;

import java.awt.Font;
import java.math.BigDecimal;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** Cash deposit screen. */
public class DepositScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JTextField amountField = new JTextField();

    public DepositScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("CASH DEPOSIT",
                "Enter the amount to deposit  ·  Available Balance Rs "
                        + ValidationUtil.formatAmount(account.getBalance()));

        addFieldLabel("AMOUNT (Rs.)", 190, 176, 324);
        amountField.setBounds(190, 198, 324, 58);
        Theme.styleField(amountField);
        Theme.restrictDigits(amountField, 9);
        amountField.setFont(Theme.INPUT_LARGE);
        amountField.setHorizontalAlignment(SwingConstants.CENTER);
        amountField.addActionListener(e -> submit());
        add(amountField);

        JLabel hint = new JLabel("Enter the cash amount and press ENTER or DEPOSIT", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(Theme.MUTED);
        hint.setBounds(150, 268, 404, 20);
        add(hint);

        KioskButton backButton = new KioskButton("BACK", KioskButton.Style.ACTION);
        backButton.setBounds(190, 330, 150, 48);
        backButton.addActionListener(e -> goBack());
        add(backButton);

        KioskButton depositButton = new KioskButton("DEPOSIT", KioskButton.Style.SUCCESS);
        depositButton.setBounds(364, 330, 150, 48);
        depositButton.addActionListener(e -> submit());
        add(depositButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"DEPOSIT", "", "", ""});
        SwingUtilities.invokeLater(amountField::requestFocusInWindow);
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
        amountField.requestFocusInWindow();
        amountField.replaceSelection(String.valueOf(digit));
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
        try {
            BigDecimal amount = ValidationUtil.parseAmount(amountField.getText());
            service.deposit(account, amount);
            clearStatus();
            String amountText = ValidationUtil.formatAmount(amount);
            kiosk.showProcessing("Counting & accepting cash...", 900, () ->
                    kiosk.showScreen(new SuccessScreen(kiosk, account,
                            "DEPOSIT SUCCESSFUL", "Cash accepted · Thank you",
                            new String[]{
                                    "Amount Deposited: Rs " + amountText,
                                    "Available Balance: Rs " + ValidationUtil.formatAmount(account.getBalance())
                            })));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            amountField.requestFocusInWindow();
        }
    }
}
