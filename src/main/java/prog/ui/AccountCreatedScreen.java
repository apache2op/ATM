package prog.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import prog.model.Account;

/** Shows the newly generated card number and one-time PIN on a paper slip. */
public class AccountCreatedScreen extends BaseScreen {

    private final Account account;

    public AccountCreatedScreen(AtmKiosk kiosk, Account account, String pin) {
        super(kiosk);
        this.account = account;
        addHeader("ACCOUNT CREATED", "Your new Dev Bank ATM account is ready");

        PaperPanel paper = new PaperPanel();
        paper.setBounds(132, 92, 440, 284);
        add(paper);

        JLabel brand = new JLabel("DEV BANK · NEW ATM CARD", SwingConstants.CENTER);
        brand.setFont(new Font("Consolas", Font.BOLD, 14));
        brand.setForeground(Theme.INK);
        brand.setBounds(10, 16, 420, 22);
        paper.add(brand);

        JLabel cardCaption = new JLabel("CARD NUMBER", SwingConstants.CENTER);
        cardCaption.setFont(new Font("Consolas", Font.BOLD, 11));
        cardCaption.setForeground(Theme.INK);
        cardCaption.setBounds(10, 58, 420, 18);
        paper.add(cardCaption);

        JLabel cardValue = new JLabel(account.getCardNumber(), SwingConstants.CENTER);
        cardValue.setFont(new Font("Consolas", Font.BOLD, 22));
        cardValue.setForeground(Theme.INK);
        cardValue.setBounds(10, 78, 420, 30);
        paper.add(cardValue);

        JLabel pinCaption = new JLabel("PIN", SwingConstants.CENTER);
        pinCaption.setFont(new Font("Consolas", Font.BOLD, 11));
        pinCaption.setForeground(Theme.INK);
        pinCaption.setBounds(10, 124, 420, 18);
        paper.add(pinCaption);

        JLabel pinValue = new JLabel(pin, SwingConstants.CENTER);
        pinValue.setFont(new Font("Consolas", Font.BOLD, 26));
        pinValue.setForeground(new Color(153, 27, 27));
        pinValue.setBounds(10, 144, 420, 34);
        paper.add(pinValue);

        JLabel note = new JLabel("<html><center>The PIN is shown only once. Please note it down safely.</center></html>",
                SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(Theme.INK);
        note.setBounds(20, 190, 400, 36);
        paper.add(note);

        JLabel demo = new JLabel("DEMO SIMULATION · NOT A REAL BANK", SwingConstants.CENTER);
        demo.setFont(new Font("Consolas", Font.BOLD, 10));
        demo.setForeground(new Color(153, 27, 27));
        demo.setBounds(10, 238, 420, 18);
        paper.add(demo);

        KioskButton menuButton = new KioskButton("MAIN MENU", KioskButton.Style.ACTION);
        menuButton.setBounds(132, 406, 200, 46);
        menuButton.addActionListener(e -> openMenu());
        add(menuButton);

        KioskButton depositButton = new KioskButton("FIRST DEPOSIT →", KioskButton.Style.SUCCESS);
        depositButton.setBounds(352, 406, 220, 46);
        depositButton.addActionListener(e -> kiosk.showScreen(new DepositScreen(kiosk, account)));
        add(depositButton);
    }

    private void openMenu() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"MAIN MENU", "", "", ""},
                new String[]{"DEPOSIT", "", "", ""});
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
            kiosk.showScreen(new DepositScreen(kiosk, account));
        }
    }
}
