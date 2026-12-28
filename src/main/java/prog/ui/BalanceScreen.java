package prog.ui;

import java.awt.Color;
import java.awt.Font;
import java.math.BigDecimal;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** Balance enquiry screen with a large animated-looking balance card. */
public class BalanceScreen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JLabel balanceLabel = new JLabel("Rs --", SwingConstants.CENTER);
    private final JLabel infoLabel = new JLabel("", SwingConstants.CENTER);

    public BalanceScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("BALANCE ENQUIRY", "Your current available balance");

        PanelCard card = new PanelCard();
        card.setBounds(92, 112, 520, 200);
        add(card);

        JLabel caption = new JLabel("AVAILABLE BALANCE", SwingConstants.CENTER);
        caption.setFont(new Font("Segoe UI", Font.BOLD, 12));
        caption.setForeground(Theme.MUTED);
        caption.setBounds(0, 24, 512, 20);
        card.add(caption);

        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 44));
        balanceLabel.setForeground(Theme.GOLD);
        balanceLabel.setBounds(0, 54, 512, 66);
        card.add(balanceLabel);

        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(Theme.MUTED);
        infoLabel.setBounds(0, 136, 512, 22);
        card.add(infoLabel);

        KioskButton menuButton = new KioskButton("MAIN MENU", KioskButton.Style.SUCCESS);
        menuButton.setBounds(132, 360, 200, 48);
        menuButton.addActionListener(e -> openMenu());
        add(menuButton);

        KioskButton exitButton = new KioskButton("EXIT", KioskButton.Style.ACTION);
        exitButton.setBounds(372, 360, 200, 48);
        exitButton.addActionListener(e -> kiosk.showScreen(new ThankYouScreen(kiosk)));
        add(exitButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"MAIN MENU", "", "", ""},
                new String[]{"EXIT", "", "", ""});
        refreshBalance();
    }

    @Override
    public void onEnter() {
        openMenu();
    }

    @Override
    public void onCancel() {
        openMenu();
    }

    @Override
    public void onFunctionKey(int index) {
        if (index == 0) {
            openMenu();
        } else if (index == 4) {
            kiosk.showScreen(new ThankYouScreen(kiosk));
        }
    }

    private void refreshBalance() {
        try {
            BigDecimal balance = service.getBalance(account);
            balanceLabel.setText("Rs " + ValidationUtil.formatAmount(balance));
            infoLabel.setText("Card " + account.getMaskedCardNumber() + "  ·  " + account.getName());
            balanceLabel.setForeground(Theme.GOLD);
            clearStatus();
        } catch (AtmException ex) {
            balanceLabel.setText("--");
            balanceLabel.setForeground(Color.LIGHT_GRAY);
            setStatus(ex.getMessage(), true);
        }
    }

    private void openMenu() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }
}
