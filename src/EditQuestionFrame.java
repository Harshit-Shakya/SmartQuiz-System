import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class EditQuestionFrame extends JFrame {

    private final int questionId;
    private final Runnable onSave;
    private final JTextArea questionArea;
    private final JTextField optionAField;
    private final JTextField optionBField;
    private final JTextField optionCField;
    private final JTextField optionDField;
    private final JComboBox<String> correctOptionBox;

    EditQuestionFrame(int questionId, String questionText, String optionA, String optionB,
                      String optionC, String optionD, String correctOption, Runnable onSave) {
        this.questionId = questionId;
        this.onSave = onSave;

        setTitle("Edit Question");
        setSize(760, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UIStyles.createPageRoot();
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = UIStyles.createPageTitle("Update Quiz Question");
        JLabel subtitle = UIStyles.createPageSubtitle("Refine wording, adjust options, and keep the answer key accurate.");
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
        questionArea.setText(questionText);

        optionAField = UIStyles.createTextField();
        optionBField = UIStyles.createTextField();
        optionCField = UIStyles.createTextField();
        optionDField = UIStyles.createTextField();
        optionAField.setText(optionA);
        optionBField.setText(optionB);
        optionCField.setText(optionC);
        optionDField.setText(optionD);
        correctOptionBox = new JComboBox<>(new String[] {"A", "B", "C", "D"});
        correctOptionBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        correctOptionBox.setSelectedItem(correctOption);

        addRow(form, gbc, 0, "Question", new JScrollPane(questionArea));
        addRow(form, gbc, 1, "Option A", optionAField);
        addRow(form, gbc, 2, "Option B", optionBField);
        addRow(form, gbc, 3, "Option C", optionCField);
        addRow(form, gbc, 4, "Option D", optionDField);
        addRow(form, gbc, 5, "Correct Option", correctOptionBox);
        root.add(form, BorderLayout.CENTER);

        JButton saveButton = UIStyles.createPrimaryButton("Update Question");
        saveButton.addActionListener(e -> updateQuestion());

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

    private void updateQuestion() {
        String question = questionArea.getText().trim();
        String optionA = optionAField.getText().trim();
        String optionB = optionBField.getText().trim();
        String optionC = optionCField.getText().trim();
        String optionD = optionDField.getText().trim();
        String correctOption = correctOptionBox.getSelectedItem().toString();

        if (question.isEmpty() || optionA.isEmpty() || optionB.isEmpty() || optionC.isEmpty() || optionD.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill in every field before updating.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE questions SET question_text=?, option_a=?, option_b=?, option_c=?, option_d=?, correct_option=? WHERE id=?"
             )) {

            ps.setString(1, question);
            ps.setString(2, optionA);
            ps.setString(3, optionB);
            ps.setString(4, optionC);
            ps.setString(5, optionD);
            ps.setString(6, correctOption);
            ps.setInt(7, questionId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Question updated successfully.");
            if (onSave != null) {
                onSave.run();
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
