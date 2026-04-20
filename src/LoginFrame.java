import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginFrame extends JFrame implements ActionListener {

    JTextField emailField;
    JPasswordField passField;
    JButton loginBtn, registerBtn;
    JComboBox<String> roleBox;

    LoginFrame() {

        setTitle("SmartQuiz System - Login");
        setSize(560, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = UIStyles.createPageRoot();
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = UIStyles.createPageTitle("SmartQuiz System");
        JLabel subtitle = UIStyles.createPageSubtitle("Sign in to continue as a student or admin.");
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
        passField = UIStyles.createPasswordField();
        roleBox = new JComboBox<>(new String[] {"student", "admin"});
        roleBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        addFormRow(card, gbc, 0, "Email", emailField);
        addFormRow(card, gbc, 1, "Password", passField);
        addFormRow(card, gbc, 2, "Login As", roleBox);

        loginBtn = UIStyles.createPrimaryButton("Login");
        loginBtn.addActionListener(this);
        registerBtn = UIStyles.createSecondaryButton("Register");
        registerBtn.addActionListener(this);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(registerBtn);
        actions.add(loginBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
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

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loginBtn) {

            String email = emailField.getText().trim();
            String pass = String.valueOf(passField.getPassword());
            String role = roleBox.getSelectedItem().toString();

            if (email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter both email and password.", "Missing Data", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Connection con = DBConnection.getConnection();
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT email, password, password_hash, role FROM users WHERE email=? AND role=?")) {

                    ps.setString(1, email);
                    ps.setString(2, role);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String storedHash = rs.getString("password_hash");
                            String storedPassword = rs.getString("password");
                            boolean passwordMatches = false;

                            if (storedHash != null && !storedHash.isEmpty()) {
                                passwordMatches = storedHash.equals(PasswordUtils.hashPassword(pass));
                            } else if (storedPassword != null) {
                                passwordMatches = storedPassword.equals(pass);
                            }

                            if (!passwordMatches) {
                                JOptionPane.showMessageDialog(this, "Invalid Details");
                                return;
                            }

                            JOptionPane.showMessageDialog(this, "Login Successful");

                            if (role.equals("admin")) {
                                new AdminDashboard();
                            } else {
                                new StudentDashboard(email);
                            }

                            dispose();

                        } else {
                            JOptionPane.showMessageDialog(this, "Invalid Details");
                        }
                    }
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        if (e.getSource() == registerBtn) {
            new RegisterFrame();
            dispose();
        }
    }
}
