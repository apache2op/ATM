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

/** Cash withdrawal screen with limit and balance validation. */
public class WithdrawalScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JTextField amountField = new JTextField();

    public WithdrawalScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("CASH WITHDRAWAL",
                "Maximum Rs. 10,000 per transaction  ·  Available Balance Rs "
                        + ValidationUtil.formatAmount(account.getBalance()));

        addFieldLabel("AMOUNT (Rs.)", 190, 176, 324);
        amountField.setBounds(190, 198, 324, 58);
        Theme.styleField(amountField);
        Theme.restrictDigits(amountField, 6);
        amountField.setFont(Theme.INPUT_LARGE);
        amountField.setHorizontalAlignment(SwingConstants.CENTER);
        amountField.addActionListener(e -> submit());
        add(amountField);

        JLabel hint = new JLabel("Cash will be dispensed after validation", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(Theme.MUTED);
        hint.setBounds(150, 268, 404, 20);
        add(hint);

        KioskButton backButton = new KioskButton("BACK", KioskButton.Style.ACTION);
        backButton.setBounds(190, 330, 150, 48);
        backButton.addActionListener(e -> goBack());
        add(backButton);

        KioskButton withdrawButton = new KioskButton("WITHDRAW", KioskButton.Style.SUCCESS);
        withdrawButton.setBounds(364, 330, 150, 48);
        withdrawButton.addActionListener(e -> submit());
        add(withdrawButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"WITHDRAW", "", "", ""});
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
            service.withdraw(account, amount);
            clearStatus();
            String amountText = ValidationUtil.formatAmount(amount);
            kiosk.showProcessing("Dispensing cash... Rs " + amountText, 1100, () ->
                    kiosk.showScreen(new SuccessScreen(kiosk, account,
                            "CASH DISPENSED", "Please collect your cash",
                            new String[]{
                                    "Amount Withdrawn: Rs " + amountText,
                                    "Available Balance: Rs " + ValidationUtil.formatAmount(account.getBalance())
                            })));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            amountField.requestFocusInWindow();
        }
    }
}
