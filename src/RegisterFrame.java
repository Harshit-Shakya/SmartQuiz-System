import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RegisterFrame extends JFrame {

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JComboBox<String> roleBox;

    RegisterFrame() {
        setTitle("SmartQuiz System - Register");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = UIStyles.createPageRoot();
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = UIStyles.createPageTitle("Create Account");
        JLabel subtitle = UIStyles.createPageSubtitle("Register a new student or admin account for SmartQuiz.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel card = UIStyles.createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        emailField = UIStyles.createTextField();
        passwordField = UIStyles.createPasswordField();
        roleBox = new JComboBox<>(new String[] {"student", "admin"});
        roleBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        addFormRow(card, gbc, 0, "Email", emailField);
        addFormRow(card, gbc, 1, "Password", passwordField);
        addFormRow(card, gbc, 2, "Role", roleBox);

        JLabel passwordHint = UIStyles.createPageSubtitle("Use at least 8 characters with uppercase, lowercase, and a number.");
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1;
        card.add(passwordHint, gbc);

        JButton registerButton = UIStyles.createPrimaryButton("Register");
        registerButton.addActionListener(e -> registerUser());

        JButton backButton = UIStyles.createSecondaryButton("Back to Login");
        backButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(backButton);
        actions.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        card.add(actions, gbc);
        root.add(card, BorderLayout.CENTER);

        setVisible(true);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        panel.add(UIStyles.createFormLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(input, gbc);
    }

    private void registerUser() {
        String email = emailField.getText().trim();
        String password = String.valueOf(passwordField.getPassword()).trim();
        String role = roleBox.getSelectedItem().toString();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email and password are required.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this, "Enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!PasswordUtils.isStrongPassword(password)) {
            JOptionPane.showMessageDialog(
                this,
                "Password must be at least 8 characters and include uppercase, lowercase, and a number.",
                "Weak Password",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement checkPs = con.prepareStatement("SELECT id FROM users WHERE email = ?")) {
                checkPs.setString(1, email);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "An account with this email already exists.", "Duplicate User", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            try (PreparedStatement insertPs = con.prepareStatement(
                    "INSERT INTO users (email, password, password_hash, role) VALUES (?, ?, ?, ?)")) {
                insertPs.setString(1, email);
                insertPs.setString(2, password);
                insertPs.setString(3, PasswordUtils.hashPassword(password));
                insertPs.setString(4, role);
                insertPs.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Registration successful. Please log in.");
            new LoginFrame();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
