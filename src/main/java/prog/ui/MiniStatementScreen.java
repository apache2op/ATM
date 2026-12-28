package prog.ui;

import java.math.BigDecimal;
import java.util.List;
import javax.swing.Timer;
import prog.model.Account;
import prog.model.TransactionRecord;
import prog.service.AtmService;
import prog.util.AtmException;

/** Mini statement screen: prints a receipt of the last 10 transactions with animation and sound. */
public class MiniStatementScreen extends BaseScreen {

    private static final int PRINT_DURATION_MS = 1100;

    private final Account account;
    private ReceiptPanel receipt;

    public MiniStatementScreen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("MINI STATEMENT", "Last 10 transactions  ·  Card " + account.getMaskedCardNumber());

        AtmService service = new AtmService();
        try {
            List<TransactionRecord> records = service.getMiniStatement(account);
            BigDecimal balance = service.getBalance(account);
            receipt = new ReceiptPanel(account, records, balance);
            receipt.setBounds(132, 92, 440, 378);
            add(receipt);
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
        }

        KioskButton menuButton = new KioskButton("MAIN MENU", KioskButton.Style.SUCCESS);
        menuButton.setBounds(132, 478, 210, 40);
        menuButton.addActionListener(e -> openMenu());
        add(menuButton);

        KioskButton exitButton = new KioskButton("EXIT", KioskButton.Style.ACTION);
        exitButton.setBounds(362, 478, 210, 40);
        exitButton.addActionListener(e -> kiosk.showScreen(new ThankYouScreen(kiosk)));
        add(exitButton);
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"MAIN MENU", "", "", ""},
                new String[]{"EXIT", "", "", ""});
        if (receipt != null) {
            startPrintingAnimation();
        }
    }

    private void startPrintingAnimation() {
        receipt.setPrintProgress(0f);
        setStatus("Printing receipt...", false);
        SoundPlayer.playReceiptPrint(PRINT_DURATION_MS);
        long startTime = System.currentTimeMillis();
        Timer timer = new Timer(25, null);
        timer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = Math.min(1f, elapsed / (float) PRINT_DURATION_MS);
            receipt.setPrintProgress(progress);
            if (progress >= 1f) {
                timer.stop();
                clearStatus();
                SoundPlayer.playBeep();
            }
        });
        timer.start();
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

    private void openMenu() {
        kiosk.showScreen(new MenuScreen(kiosk, account));
    }
}
