package prog.ui;

import java.math.BigDecimal;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** Fast cash screen: quick withdrawal buttons for fixed amounts. */
public class FastCashScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();

    public FastCashScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("FAST CASH",
                "Select an amount to withdraw  ·  Available Balance Rs "
                        + ValidationUtil.formatAmount(account.getBalance()));

        int[] amounts = {100, 500, 1000, 2000, 5000, 10000};
        for (int i = 0; i < amounts.length; i++) {
            final int amount = amounts[i];
            KioskButton button = new KioskButton("Rs " + amount, KioskButton.Style.AMOUNT);
            int column = i % 2;
            int row = i / 2;
            button.setBounds(column == 0 ? 72 : 374, 104 + row * 78, 258, 62);
            button.addActionListener(e -> withdraw(amount));
            add(button);
        }

        KioskButton backButton = new KioskButton("BACK", KioskButton.Style.ACTION);
        backButton.setBounds(267, 366, 170, 46);
        backButton.addActionListener(e -> goBack());
        add(backButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"", "", "", ""});
    }

    @Override
    public void onCancel() {
        goBack();
    }

    @Override
    public void onFunctionKey(int index) {
        if (index == 3) {
            goBack();
        }
    }

    private void goBack() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }

    private void withdraw(int amount) {
        try {
            service.withdraw(account, BigDecimal.valueOf(amount));
            clearStatus();
            kiosk.showProcessing("Dispensing cash... Rs " + amount, 1100, () ->
                    kiosk.showScreen(new SuccessScreen(kiosk, account,
                            "CASH DISPENSED", "Please collect your cash",
                            new String[]{
                                    "Amount Withdrawn: Rs " + amount,
                                    "Available Balance: Rs " + ValidationUtil.formatAmount(account.getBalance())
                            })));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
        }
    }
}
