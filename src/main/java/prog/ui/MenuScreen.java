package prog.ui;

import prog.model.Account;

/** Main transaction menu. Options can be clicked on screen or selected with side buttons. */
public class MenuScreen extends BaseScreen {

    private final Account account;

    public MenuScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("SELECT TRANSACTION",
                "Welcome, " + account.getName() + "  ·  Card " + account.getMaskedCardNumber());

        String[] labels = {
                "WITHDRAW CASH", "FAST CASH", "BALANCE ENQUIRY", "MINI STATEMENT",
                "DEPOSIT CASH", "PIN CHANGE", "CLOSE ACCOUNT", "EXIT"
        };
        KioskButton.Style[] styles = {
                KioskButton.Style.MENU, KioskButton.Style.MENU,
                KioskButton.Style.MENU, KioskButton.Style.MENU,
                KioskButton.Style.MENU_ALT, KioskButton.Style.MENU_ALT,
                KioskButton.Style.MENU_ALT, KioskButton.Style.MENU_ALT
        };

        for (int i = 0; i < labels.length; i++) {
            final int option = i;
            KioskButton button = new KioskButton(labels[i], styles[i]);
            int column = i / 4;
            int row = i % 4;
            button.setBounds(column == 0 ? 32 : 362, 104 + row * 86, 310, 76);
            button.addActionListener(e -> openOption(option));
            add(button);
        }
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"WITHDRAW", "FAST CASH", "BALANCE", "MINI STMT"},
                new String[]{"DEPOSIT", "PIN CHANGE", "CLOSE A/C", "EXIT"});
    }

    @Override
    public void onCancel() {
        logout();
    }

    @Override
    public void onFunctionKey(int index) {
        openOption(index);
    }

    private void openOption(int option) {
        switch (option) {
            case 0:
                kiosk.showScreen(new WithdrawalScreen(kiosk, account));
                break;
            case 1:
                kiosk.showScreen(new FastCashScreen(kiosk, account));
                break;
            case 2:
                kiosk.showScreen(new BalanceScreen(kiosk, account));
                break;
            case 3:
                kiosk.showScreen(new MiniStatementScreen(kiosk, account));
                break;
            case 4:
                kiosk.showScreen(new DepositScreen(kiosk, account));
                break;
            case 5:
                kiosk.showScreen(new PinScreen(kiosk, account));
                break;
            case 6:
                kiosk.showScreen(new CloseAccountScreen(kiosk, account));
                break;
            case 7:
                logout();
                break;
            default:
                break;
        }
    }

    private void logout() {
        kiosk.showScreen(new ThankYouScreen(kiosk));
    }
}
