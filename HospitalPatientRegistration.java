import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HospitalPatientRegistration extends JFrame {

    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<String> genderCombo;
    private JComboBox<String> bloodGroupCombo;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextArea addressArea;
    private DefaultTableModel tableModel;
    private JTable patientTable;
    private int patientCounter = 1001;

    public HospitalPatientRegistration() {
        setTitle("Hospital Patient Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header
        JLabel titleLabel = new JLabel("Hospital Patient Registration", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Patient Details"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        ageField = new JTextField(10);
        genderCombo = new JComboBox<>(new String[]{"Select", "Male", "Female", "Other"});
        bloodGroupCombo = new JComboBox<>(new String[]{
            "Select", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });
        phoneField = new JTextField(15);
        emailField = new JTextField(20);
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScrollPane = new JScrollPane(addressArea);

        int row = 0;
        addField(formPanel, gbc, row++, "Full Name *:", nameField);
        addField(formPanel, gbc, row++, "Age *:", ageField);
        addField(formPanel, gbc, row++, "Gender *:", genderCombo);
        addField(formPanel, gbc, row++, "Blood Group:", bloodGroupCombo);
        addField(formPanel, gbc, row++, "Phone Number *:", phoneField);
        addField(formPanel, gbc, row++, "Email:", emailField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Address *:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        formPanel.add(addressScrollPane, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        JButton registerButton = new JButton("Register Patient");
        JButton clearButton = new JButton("Clear Form");
        JButton deleteButton = new JButton("Remove Selected");

        registerButton.addActionListener(e -> registerPatient());
        clearButton.addActionListener(e -> clearForm());
        deleteButton.addActionListener(e -> removeSelectedPatient());

        buttonPanel.add(registerButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(deleteButton);

        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setPreferredSize(new Dimension(370, 0));
        leftPanel.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Registered Patients Table
        String[] columns = {"Patient ID", "Name", "Age", "Gender", "Blood Group", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientTable = new JTable(tableModel);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] widths = {80, 140, 50, 70, 85, 110, 150, 180};
        for (int i = 0; i < widths.length; i++) {
            patientTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane tableScrollPane = new JScrollPane(patientTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Registered Patients"));

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);

        add(mainPanel);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void registerPatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        String bloodGroup = bloodGroupCombo.getSelectedIndex() == 0
                ? "Not Specified"
                : (String) bloodGroupCombo.getSelectedItem();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressArea.getText().trim();

        if (name.isEmpty()) {
            showError("Please enter the patient's full name.");
            nameField.requestFocus();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age < 0 || age > 130) {
                showError("Please enter a valid age between 0 and 130.");
                ageField.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Age must be a valid number.");
            ageField.requestFocus();
            return;
        }

        if ("Select".equals(gender)) {
            showError("Please select a gender.");
            genderCombo.requestFocus();
            return;
        }

        if (!phone.matches("\\+?\\d[\\d\\s-]{6,14}\\d")) {
            showError("Please enter a valid contact phone number.");
            phoneField.requestFocus();
            return;
        }

        if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Please enter a valid email address or leave it blank.");
            emailField.requestFocus();
            return;
        }

        if (address.isEmpty()) {
            showError("Please enter the patient's address.");
            addressArea.requestFocus();
            return;
        }

        String patientId = "PT-" + (patientCounter++);
        Object[] rowData = {
            patientId,
            name,
            age,
            gender,
            bloodGroup,
            phone,
            email.isEmpty() ? "N/A" : email,
            address.replaceAll("\\s+", " ")
        };

        tableModel.addRow(rowData);
        JOptionPane.showMessageDialog(
            this,
            "Patient registered successfully!\nPatient ID: " + patientId,
            "Registration Complete",
            JOptionPane.INFORMATION_MESSAGE
        );
        clearForm();
    }

    private void removeSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a patient record from the table to remove.");
            return;
        }
        tableModel.removeRow(selectedRow);
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        genderCombo.setSelectedIndex(0);
        bloodGroupCombo.setSelectedIndex(0);
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        nameField.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HospitalPatientRegistration().setVisible(true));
    }
}