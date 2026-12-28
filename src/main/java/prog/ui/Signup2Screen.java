package prog.ui;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** Signup step 2 of 3: additional KYC details. */
public class Signup2Screen extends BaseScreen {

    private final Account account;
    private final JComboBox<String> religionCombo;
    private final JComboBox<String> categoryCombo;
    private final JComboBox<String> incomeCombo;
    private final JComboBox<String> educationCombo;
    private final JComboBox<String> occupationCombo;
    private final JTextField panField = new JTextField();
    private final JTextField aadharField = new JTextField();
    private final JRadioButton seniorYes = new JRadioButton("Yes");
    private final JRadioButton seniorNo = new JRadioButton("No");
    private final JRadioButton existingYes = new JRadioButton("Yes");
    private final JRadioButton existingNo = new JRadioButton("No");

    public Signup2Screen(AtmKiosk kiosk, Account account) {
        super(kiosk);
        this.account = account;
        addHeader("OPEN NEW ACCOUNT", "Step 2 of 3 · Additional Details · Form No. " + account.getFormNo());

        String[] religions = {"Hindu", "Muslim", "Sikh", "Christian", "Other"};
        String[] categories = {"General", "OBC", "SC", "ST", "Other"};
        String[] incomes = {"Null", "<1,50,000", "<2,50,000", "<5,00,000", "Upto 10,00,000", "Above 10,00,000"};
        String[] educations = {"Non-Graduate", "Graduate", "Post-Graduate", "Doctorate", "Others"};
        String[] occupations = {"Salaried", "Self-Employed", "Business", "Student", "Retired", "Others"};

        religionCombo = addCombo("RELIGION", religions, 36, 96);
        categoryCombo = addCombo("CATEGORY", categories, 36, 156);
        incomeCombo = addCombo("INCOME", incomes, 36, 216);
        educationCombo = addCombo("EDUCATION", educations, 36, 276);
        occupationCombo = addCombo("OCCUPATION", occupations, 36, 336);

        addTextField("PAN NUMBER", panField, 362, 96, 306);
        addFieldLabel("AADHAR NUMBER (12 digits)", 362, 156, 306);
        aadharField.setBounds(362, 174, 306, 30);
        Theme.styleField(aadharField);
        Theme.restrictDigits(aadharField, 12);
        aadharField.setFont(Theme.BODY);
        add(aadharField);

        addFieldLabel("SENIOR CITIZEN", 362, 216, 306);
        setupYesNo(seniorYes, seniorNo, 362, 236);
        addFieldLabel("EXISTING ACCOUNT", 362, 276, 306);
        setupYesNo(existingYes, existingNo, 362, 296);

        KioskButton backButton = new KioskButton("← BACK", KioskButton.Style.ACTION);
        backButton.setBounds(36, 468, 150, 44);
        backButton.addActionListener(e -> goBack());
        add(backButton);

        KioskButton nextButton = new KioskButton("NEXT →", KioskButton.Style.SUCCESS);
        nextButton.setBounds(518, 468, 150, 44);
        nextButton.addActionListener(e -> submit());
        add(nextButton);

        prefill();
    }

    private JComboBox<String> addCombo(String label, String[] items, int x, int y) {
        addFieldLabel(label, x, y, 306);
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBounds(x, y + 18, 306, 30);
        Theme.styleCombo(combo);
        add(combo);
        return combo;
    }

    private void addTextField(String label, JTextField field, int x, int y, int width) {
        addFieldLabel(label, x, y, width);
        field.setBounds(x, y + 18, width, 30);
        Theme.styleField(field);
        field.setFont(Theme.BODY);
        add(field);
    }

    private void setupYesNo(JRadioButton yes, JRadioButton no, int x, int y) {
        Theme.styleRadio(yes);
        Theme.styleRadio(no);
        yes.setBounds(x, y, 80, 24);
        no.setBounds(x + 90, y, 80, 24);
        ButtonGroup group = new ButtonGroup();
        group.add(yes);
        group.add(no);
        add(yes);
        add(no);
    }

    private void prefill() {
        if (account.getReligion() != null) {
            religionCombo.setSelectedItem(account.getReligion());
        }
        if (account.getCategory() != null) {
            categoryCombo.setSelectedItem(account.getCategory());
        }
        if (account.getIncome() != null) {
            incomeCombo.setSelectedItem(account.getIncome());
        }
        if (account.getEducation() != null) {
            educationCombo.setSelectedItem(account.getEducation());
        }
        if (account.getOccupation() != null) {
            occupationCombo.setSelectedItem(account.getOccupation());
        }
        panField.setText(account.getPan() == null ? "" : account.getPan());
        aadharField.setText(account.getAadhar() == null ? "" : account.getAadhar());
        seniorYes.setSelected("Yes".equals(account.getSeniorCitizen()));
        seniorNo.setSelected("No".equals(account.getSeniorCitizen()));
        existingYes.setSelected("Yes".equals(account.getExistingAccount()));
        existingNo.setSelected("No".equals(account.getExistingAccount()));
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "BACK"},
                new String[]{"NEXT", "", "", ""});
        SwingUtilities.invokeLater(panField::requestFocusInWindow);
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
        kiosk.showScreen(new SignupScreen(kiosk, account));
    }

    private void submit() {
        String pan = panField.getText().trim();
        String aadhar = aadharField.getText().trim();
        String seniorCitizen = seniorYes.isSelected() ? "Yes" : seniorNo.isSelected() ? "No" : null;
        String existingAccount = existingYes.isSelected() ? "Yes" : existingNo.isSelected() ? "No" : null;

        try {
            if (ValidationUtil.isBlank(pan)) {
                throw new AtmException("Please enter your PAN Number");
            }
            if (!aadhar.matches("\\d{12}")) {
                throw new AtmException("Aadhar Number must be 12 digits");
            }
            if (seniorCitizen == null) {
                throw new AtmException("Please select Senior Citizen (Yes/No)");
            }
            if (existingAccount == null) {
                throw new AtmException("Please select Existing Account (Yes/No)");
            }

            account.setReligion((String) religionCombo.getSelectedItem());
            account.setCategory((String) categoryCombo.getSelectedItem());
            account.setIncome((String) incomeCombo.getSelectedItem());
            account.setEducation((String) educationCombo.getSelectedItem());
            account.setOccupation((String) occupationCombo.getSelectedItem());
            account.setPan(pan);
            account.setAadhar(aadhar);
            account.setSeniorCitizen(seniorCitizen);
            account.setExistingAccount(existingAccount);

            kiosk.showScreen(new Signup3Screen(kiosk, account));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
        }
    }
}
