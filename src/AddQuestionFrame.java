import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddQuestionFrame extends JFrame {

    private final JTextArea questionArea;
    private final JTextField optionAField;
    private final JTextField optionBField;
    private final JTextField optionCField;
    private final JTextField optionDField;
    private final JComboBox<String> correctOptionBox;

    AddQuestionFrame() {
        setTitle("Add Question");
        setSize(760, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UIStyles.createPageRoot();
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = UIStyles.createPageTitle("Create Quiz Question");
        JLabel subtitle = UIStyles.createPageSubtitle("Add clear options and set the correct answer for the quiz bank.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = UIStyles.createCardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        questionArea = new JTextArea(4, 24);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        optionAField = UIStyles.createTextField();
        optionBField = UIStyles.createTextField();
        optionCField = UIStyles.createTextField();
        optionDField = UIStyles.createTextField();
        correctOptionBox = new JComboBox<>(new String[] {"A", "B", "C", "D"});
        correctOptionBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        addRow(form, gbc, 0, "Question", new JScrollPane(questionArea));
        addRow(form, gbc, 1, "Option A", optionAField);
        addRow(form, gbc, 2, "Option B", optionBField);
        addRow(form, gbc, 3, "Option C", optionCField);
        addRow(form, gbc, 4, "Option D", optionDField);
        addRow(form, gbc, 5, "Correct Option", correctOptionBox);
        root.add(form, BorderLayout.CENTER);

        JButton saveButton = UIStyles.createPrimaryButton("Save Question");
        saveButton.addActionListener(e -> saveQuestion());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionPanel.setOpaque(false);
        actionPanel.add(saveButton);
        root.add(actionPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(UIStyles.createFormLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(input, gbc);
    }

    private void saveQuestion() {
        String question = questionArea.getText().trim();
        String optionA = optionAField.getText().trim();
        String optionB = optionBField.getText().trim();
        String optionC = optionCField.getText().trim();
        String optionD = optionDField.getText().trim();
        String correctOption = correctOptionBox.getSelectedItem().toString();

        if (question.isEmpty() || optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() || optionD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in every field before saving.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_option) "
                     + "VALUES (?, ?, ?, ?, ?, ?)"
             )) {

            ps.setString(1, question);
            ps.setString(2, optionA);
            ps.setString(3, optionB);
            ps.setString(4, optionC);
            ps.setString(5, optionD);
            ps.setString(6, correctOption);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Question saved successfully.");
            questionArea.setText("");
            optionAField.setText("");
            optionBField.setText("");
            optionCField.setText("");
            optionDField.setText("");
            correctOptionBox.setSelectedIndex(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
