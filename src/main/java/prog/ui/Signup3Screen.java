package prog.ui;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.service.AtmService;
import prog.util.AtmException;

/** Signup step 3 of 3: account type and facilities; saves the account in one step. */
public class Signup3Screen extends BaseScreen {

    private final Account account;
    private final AtmService service = new AtmService();
    private final JRadioButton savingRadio = new JRadioButton("Saving Account");
    private final JRadioButton fixedDepositRadio = new JRadioButton("Fixed Deposit Account");
    private final JRadioButton currentRadio = new JRadioButton("Current Account");
    private final JRadioButton recurringRadio = new JRadioButton("Recurring Deposit Account");
    private final JCheckBox atmCardCheck = new JCheckBox("ATM CARD");
    private final JCheckBox internetCheck = new JCheckBox("Internet Banking");
    private final JCheckBox mobileCheck = new JCheckBox("Mobile Banking");
    private final JCheckBox emailCheck = new JCheckBox("EMAIL Alerts");
    private final JCheckBox chequeCheck = new JCheckBox("Cheque Book");
    private final JCheckBox eStatementCheck = new JCheckBox("E-Statement");
    private final JCheckBox declarationCheck =
            new JCheckBox("I declare that the details entered above are correct.");

    public Signup3Screen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("OPEN NEW ACCOUNT", "Step 3 of 3 · Account Type & Facilities · Form No. " + account.getFormNo());

        addFieldLabel("ACCOUNT TYPE", 36, 96, 632);
        setupRadio(savingRadio, 36, 118, 300);
        setupRadio(fixedDepositRadio, 362, 118, 320);
        setupRadio(currentRadio, 36, 146, 300);
        setupRadio(recurringRadio, 362, 146, 320);
        ButtonGroup accountTypeGroup = new ButtonGroup();
        accountTypeGroup.add(savingRadio);
        accountTypeGroup.add(fixedDepositRadio);
        accountTypeGroup.add(currentRadio);
        accountTypeGroup.add(recurringRadio);

        addFieldLabel("SERVICES REQUIRED", 36, 190, 632);
        setupCheckBox(atmCardCheck, 36, 212, 300);
        setupCheckBox(internetCheck, 362, 212, 320);
        setupCheckBox(mobileCheck, 36, 242, 300);
        setupCheckBox(emailCheck, 362, 242, 320);
        setupCheckBox(chequeCheck, 36, 272, 300);
        setupCheckBox(eStatementCheck, 362, 272, 320);

        Theme.styleCheckBox(declarationCheck);
        declarationCheck.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        declarationCheck.setBounds(36, 314, 632, 24);
        add(declarationCheck);

        JLabel note = new JLabel("Your 16-digit card number and 4-digit PIN will be generated after you submit.");
        note.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
        note.setForeground(Theme.MUTED);
        note.setBounds(36, 346, 632, 20);
        add(note);

        KioskButton backButton = new KioskButton("← BACK", KioskButton.Style.ACTION);
        backButton.setBounds(36, 468, 150, 44);
        backButton.addActionListener(e -> goBack());
        add(backButton);

        KioskButton submitButton = new KioskButton("SUBMIT", KioskButton.Style.SUCCESS);
        submitButton.setBounds(518, 468, 150, 44);
        submitButton.addActionListener(e -> submit());
        add(submitButton);

        prefill();
    }

    private void setupRadio(JRadioButton radio, int x, int y, int width) {
        Theme.styleRadio(radio);
        radio.setBounds(x, y, width, 24);
        add(radio);
    }

    private void setupCheckBox(JCheckBox checkBox, int x, int y, int width) {
        Theme.styleCheckBox(checkBox);
        checkBox.setBounds(x, y, width, 24);
        add(checkBox);
    }

    private void prefill() {
        String accountType = account.getAccountType();
        if ("Saving Account".equals(accountType)) {
            savingRadio.setSelected(true);
        } else if ("Fixed Deposit Account".equals(accountType)) {
            fixedDepositRadio.setSelected(true);
        } else if ("Current Account".equals(accountType)) {
            currentRadio.setSelected(true);
        } else if ("Recurring Deposit Account".equals(accountType)) {
            recurringRadio.setSelected(true);
        }
        String facilities = account.getFacilities();
        if (facilities != null) {
            atmCardCheck.setSelected(facilities.contains("ATM Card"));
            internetCheck.setSelected(facilities.contains("Internet Banking"));
            mobileCheck.setSelected(facilities.contains("Mobile Banking"));
            emailCheck.setSelected(facilities.contains("EMAIL Alerts"));
            chequeCheck.setSelected(facilities.contains("Cheque Book"));
            eStatementCheck.setSelected(facilities.contains("E-Statement"));
        }
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"SUBMIT", "", "", ""});
        SwingUtilities.invokeLater(savingRadio::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        submit();
    }

    @Override
    public void onCancel() {
        kiosk.showScreen(new LoginScreen(kiosk));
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
        kiosk.showScreen(new Signup2Screen(kiosk, account));
    }

    private void submit() {
        String accountType = savingRadio.isSelected() ? "Saving Account"
                : fixedDepositRadio.isSelected() ? "Fixed Deposit Account"
                : currentRadio.isSelected() ? "Current Account"
                : recurringRadio.isSelected() ? "Recurring Deposit Account" : null;

        if (accountType == null) {
            setStatus("Please select an Account Type", true);
            return;
        }
        if (!declarationCheck.isSelected()) {
            setStatus("Please accept the declaration to continue", true);
            return;
        }

        StringBuilder facilities = new StringBuilder();
        appendFacility(facilities, atmCardCheck, "ATM Card");
        appendFacility(facilities, internetCheck, "Internet Banking");
        appendFacility(facilities, mobileCheck, "Mobile Banking");
        appendFacility(facilities, emailCheck, "EMAIL Alerts");
        appendFacility(facilities, chequeCheck, "Cheque Book");
        appendFacility(facilities, eStatementCheck, "E-Statement");

        account.setAccountType(accountType);
        account.setFacilities(facilities.length() == 0 ? "None" : facilities.toString());

        String pin;
        try {
            pin = service.registerAccount(account);
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
            return;
        }

        final String generatedPin = pin;
        kiosk.showProcessing("Creating your account...", 800,
                () -> kiosk.showScreen(new AccountCreatedScreen(kiosk, account, generatedPin)));
    }

    private static void appendFacility(StringBuilder sb, JCheckBox checkBox, String name) {
        if (!checkBox.isSelected()) {
            return;
        }
        if (sb.length() > 0) {
            sb.append(", ");
        }
        sb.append(name);
    }
}
