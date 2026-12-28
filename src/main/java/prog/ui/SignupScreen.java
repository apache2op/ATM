package prog.ui;

import com.toedter.calendar.JDateChooser;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import javax.swing.ButtonGroup;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import prog.model.Account;
import prog.util.AtmException;
import prog.util.ValidationUtil;

/** Signup step 1 of 3: personal details. */
public class SignupScreen extends BaseScreen {

    private static final Random RANDOM = new Random();

    private final Account account;
    private final JTextField nameField = new JTextField();
    private final JTextField fatherField = new JTextField();
    private final JDateChooser dobChooser = new JDateChooser();
    private final JTextField emailField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField cityField = new JTextField();
    private final JTextField pincodeField = new JTextField();
    private final JTextField stateField = new JTextField();
    private final JRadioButton maleRadio = new JRadioButton("Male");
    private final JRadioButton femaleRadio = new JRadioButton("Female");
    private final JRadioButton marriedRadio = new JRadioButton("Married");
    private final JRadioButton unmarriedRadio = new JRadioButton("Unmarried");
    private final JRadioButton otherRadio = new JRadioButton("Other");

    public SignupScreen(AtmKiosk kiosk, Account existing) {
        super(kiosk);
        account = (existing != null) ? existing : new Account();
        if (account.getFormNo() == null) {
            account.setFormNo(String.valueOf(1000 + RANDOM.nextInt(9000)));
        }
        addHeader("OPEN NEW ACCOUNT", "Step 1 of 3 · Personal Details · Form No. " + account.getFormNo());

        addTextField("NAME", nameField, 36, 96, 306);
        addTextField("FATHER'S NAME", fatherField, 36, 154, 306);
        addFieldLabel("DATE OF BIRTH (dd/MM/yyyy)", 36, 212, 306);
        dobChooser.setBounds(36, 230, 306, 30);
        Theme.styleDateChooser(dobChooser);
        add(dobChooser);
        addTextField("EMAIL ADDRESS", emailField, 36, 270, 306);
        addTextField("ADDRESS", addressField, 36, 328, 306);
        addTextField("CITY", cityField, 36, 386, 306);

        addFieldLabel("PIN CODE", 362, 96, 306);
        pincodeField.setBounds(362, 114, 306, 30);
        Theme.styleField(pincodeField);
        Theme.restrictDigits(pincodeField, 6);
        pincodeField.setFont(Theme.BODY);
        add(pincodeField);
        addTextField("STATE", stateField, 362, 154, 306);

        addFieldLabel("GENDER", 362, 212, 306);
        Theme.styleRadio(maleRadio);
        Theme.styleRadio(femaleRadio);
        maleRadio.setBounds(362, 232, 90, 24);
        femaleRadio.setBounds(462, 232, 100, 24);
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        add(maleRadio);
        add(femaleRadio);

        addFieldLabel("MARITAL STATUS", 362, 270, 306);
        Theme.styleRadio(marriedRadio);
        Theme.styleRadio(unmarriedRadio);
        Theme.styleRadio(otherRadio);
        marriedRadio.setBounds(362, 290, 90, 24);
        unmarriedRadio.setBounds(452, 290, 105, 24);
        otherRadio.setBounds(562, 290, 80, 24);
        ButtonGroup maritalGroup = new ButtonGroup();
        maritalGroup.add(marriedRadio);
        maritalGroup.add(unmarriedRadio);
        maritalGroup.add(otherRadio);
        add(marriedRadio);
        add(unmarriedRadio);
        add(otherRadio);

        KioskButton cancelButton = new KioskButton("CANCEL", KioskButton.Style.ACTION);
        cancelButton.setBounds(36, 468, 150, 44);
        cancelButton.addActionListener(e -> kiosk.showScreen(new LoginScreen(kiosk)));
        add(cancelButton);

        KioskButton nextButton = new KioskButton("NEXT →", KioskButton.Style.SUCCESS);
        nextButton.setBounds(518, 468, 150, 44);
        nextButton.addActionListener(e -> submit());
        add(nextButton);

        prefill();
    }

    private void addTextField(String label, JTextField field, int x, int y, int width) {
        addFieldLabel(label, x, y, width);
        field.setBounds(x, y + 18, width, 30);
        Theme.styleField(field);
        field.setFont(Theme.BODY);
        add(field);
    }

    private void prefill() {
        if (account.getName() == null) {
            return;
        }
        nameField.setText(account.getName());
        fatherField.setText(account.getFatherName());
        emailField.setText(account.getEmail());
        addressField.setText(account.getAddress());
        cityField.setText(account.getCity());
        pincodeField.setText(account.getPincode());
        stateField.setText(account.getState());
        if ("Male".equals(account.getGender())) {
            maleRadio.setSelected(true);
        } else if ("Female".equals(account.getGender())) {
            femaleRadio.setSelected(true);
        }
        if ("Married".equals(account.getMaritalStatus())) {
            marriedRadio.setSelected(true);
        } else if ("Unmarried".equals(account.getMaritalStatus())) {
            unmarriedRadio.setSelected(true);
        } else if ("Other".equals(account.getMaritalStatus())) {
            otherRadio.setSelected(true);
        }
        if (account.getDob() != null) {
            try {
                dobChooser.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(account.getDob()));
            } catch (ParseException ignored) {
                // leave the date empty if the saved format is unexpected
            }
        }
    }

    @Override
    public void onShown() {
        kiosk.setSideButtons(
                new String[]{"", "", "", "CANCEL"},
                new String[]{"NEXT", "", "", ""});
        SwingUtilities.invokeLater(nameField::requestFocusInWindow);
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
            onCancel();
        } else if (index == 4) {
            submit();
        }
    }

    private void submit() {
        String name = nameField.getText().trim();
        String fatherName = fatherField.getText().trim();
        Date selectedDate = dobChooser.getDate();
        String dob = (selectedDate == null) ? "" : new SimpleDateFormat("dd/MM/yyyy").format(selectedDate);
        String gender = maleRadio.isSelected() ? "Male" : femaleRadio.isSelected() ? "Female" : null;
        String email = emailField.getText().trim();
        String marital = marriedRadio.isSelected() ? "Married"
                : unmarriedRadio.isSelected() ? "Unmarried"
                : otherRadio.isSelected() ? "Other" : null;
        String address = addressField.getText().trim();
        String city = cityField.getText().trim();
        String pincode = pincodeField.getText().trim();
        String state = stateField.getText().trim();

        try {
            if (ValidationUtil.isBlank(name)) {
                throw new AtmException("Please enter your Name");
            }
            if (ValidationUtil.isBlank(fatherName)) {
                throw new AtmException("Please enter your Father's Name");
            }
            if (ValidationUtil.isBlank(dob)) {
                throw new AtmException("Please select your Date of Birth");
            }
            if (gender == null) {
                throw new AtmException("Please select your Gender");
            }
            if (!ValidationUtil.isValidEmail(email)) {
                throw new AtmException("Please enter a valid Email Address");
            }
            if (marital == null) {
                throw new AtmException("Please select your Marital Status");
            }
            if (ValidationUtil.isBlank(address)) {
                throw new AtmException("Please enter your Address");
            }
            if (ValidationUtil.isBlank(city)) {
                throw new AtmException("Please enter your City");
            }
            if (!pincode.matches("\\d{6}")) {
                throw new AtmException("Please enter a 6-digit Pin Code");
            }
            if (ValidationUtil.isBlank(state)) {
                throw new AtmException("Please enter your State");
            }

            account.setName(name);
            account.setFatherName(fatherName);
            account.setDob(dob);
            account.setGender(gender);
            account.setEmail(email);
            account.setMaritalStatus(marital);
            account.setAddress(address);
            account.setCity(city);
            account.setPincode(pincode);
            account.setState(state);

            kiosk.showScreen(new Signup2Screen(kiosk, account));
        } catch (AtmException ex) {
            setStatus(ex.getMessage(), true);
        }
    }
}
