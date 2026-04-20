import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends JFrame {

    private final String email;
    private final List<Question> questions;
    private ButtonGroup optionsGroup;
    private JRadioButton optionAButton;
    private JRadioButton optionBButton;
    private JRadioButton optionCButton;
    private JRadioButton optionDButton;
    private JLabel progressPillLabel;
    private JLabel questionCountLabel;
    private JLabel questionTextLabel;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JButton previousButton;
    private JButton nextButton;
    private JButton submitButton;
    private int currentIndex;
    private final String[] selectedAnswers;

    StudentDashboard(String email) {
        this.email = email;
        this.questions = loadQuestions();
        this.selectedAnswers = new String[questions.size()];

        setTitle("SmartQuiz System - Student Dashboard");
        setSize(1040, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(24, 24));
        root.setBorder(new EmptyBorder(22, 22, 22, 22));
        root.setBackground(new Color(239, 244, 248));
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainPanel(), BorderLayout.CENTER);

        if (questions.isEmpty()) {
            showEmptyState();
        } else {
            moveToQuestion(0);
        }

        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(260, 680));
        side.setBackground(new Color(19, 42, 63));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(28, 22, 28, 22));

        JLabel brand = new JLabel("SMARTQUIZ");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Student workspace");
        subtitle.setForeground(new Color(180, 204, 224));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel userCard = new JPanel();
        userCard.setBackground(new Color(31, 59, 84));
        userCard.setLayout(new BoxLayout(userCard, BoxLayout.Y_AXIS));
        userCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel userLabel = new JLabel("Signed in as");
        userLabel.setForeground(new Color(180, 204, 224));
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel emailLabel = new JLabel("<html><body style='width:180px'>" + email + "</body></html>");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JLabel hintLabel = new JLabel("<html><body style='width:180px'>Move through the quiz, review your answers, and submit when ready.</body></html>");
        hintLabel.setForeground(new Color(198, 216, 231));
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        userCard.add(userLabel);
        userCard.add(Box.createRigidArea(new Dimension(0, 10)));
        userCard.add(emailLabel);
        userCard.add(Box.createRigidArea(new Dimension(0, 12)));
        userCard.add(hintLabel);

        JPanel legend = new JPanel();
        legend.setBackground(new Color(19, 42, 63));
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        legend.setAlignmentX(Component.LEFT_ALIGNMENT);

        legend.add(createLegendItem(new Color(23, 111, 235), "Question progress"));
        legend.add(Box.createRigidArea(new Dimension(0, 10)));
        legend.add(createLegendItem(new Color(16, 185, 129), "Answered count"));
        legend.add(Box.createRigidArea(new Dimension(0, 10)));
        legend.add(createLegendItem(new Color(245, 158, 11), "Ready to submit"));

        side.add(brand);
        side.add(Box.createRigidArea(new Dimension(0, 6)));
        side.add(subtitle);
        side.add(Box.createRigidArea(new Dimension(0, 28)));
        side.add(userCard);
        side.add(Box.createRigidArea(new Dimension(0, 26)));
        side.add(legend);
        side.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        logoutButton.setBackground(new Color(192, 57, 43));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logoutButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        side.add(logoutButton);

        return side;
    }

    private JPanel createLegendItem(Color dotColor, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        item.setOpaque(false);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(12, 12));
        dot.setBackground(dotColor);

        JLabel label = new JLabel(text);
        label.setForeground(new Color(214, 227, 238));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        item.add(dot);
        item.add(label);
        return item;
    }

    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 22));
        main.setOpaque(false);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(24, 26, 24, 26));

        progressPillLabel = new JLabel("Quiz in progress");
        progressPillLabel.setOpaque(true);
        progressPillLabel.setBackground(new Color(230, 240, 255));
        progressPillLabel.setForeground(new Color(23, 111, 235));
        progressPillLabel.setBorder(new EmptyBorder(6, 12, 6, 12));
        progressPillLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        progressPillLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Answer with confidence");
        title.setForeground(new Color(24, 39, 58));
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));

        JLabel subtitle = new JLabel("Each question is shown one at a time so you can stay focused and review as you go.");
        subtitle.setForeground(new Color(95, 109, 126));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        progressBar = new JProgressBar();
        progressBar.setMinimum(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(23, 111, 235));
        progressBar.setBackground(new Color(232, 237, 241));
        progressBar.setBorder(BorderFactory.createEmptyBorder());
        progressBar.setPreferredSize(new Dimension(100, 22));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        header.add(progressPillLabel);
        header.add(Box.createRigidArea(new Dimension(0, 16)));
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        header.add(Box.createRigidArea(new Dimension(0, 18)));
        header.add(progressBar);

        JPanel quizCard = new JPanel();
        quizCard.setLayout(new BoxLayout(quizCard, BoxLayout.Y_AXIS));
        quizCard.setBackground(Color.WHITE);
        quizCard.setBorder(new EmptyBorder(28, 28, 28, 28));

        questionCountLabel = new JLabel();
        questionCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        questionCountLabel.setForeground(new Color(23, 111, 235));

        questionTextLabel = new JLabel();
        questionTextLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        questionTextLabel.setForeground(new Color(24, 39, 58));

        optionAButton = createOptionButton();
        optionBButton = createOptionButton();
        optionCButton = createOptionButton();
        optionDButton = createOptionButton();

        optionsGroup = new ButtonGroup();
        optionsGroup.add(optionAButton);
        optionsGroup.add(optionBButton);
        optionsGroup.add(optionCButton);
        optionsGroup.add(optionDButton);

        quizCard.add(questionCountLabel);
        quizCard.add(Box.createRigidArea(new Dimension(0, 16)));
        quizCard.add(questionTextLabel);
        quizCard.add(Box.createRigidArea(new Dimension(0, 24)));
        quizCard.add(optionAButton);
        quizCard.add(Box.createRigidArea(new Dimension(0, 14)));
        quizCard.add(optionBButton);
        quizCard.add(Box.createRigidArea(new Dimension(0, 14)));
        quizCard.add(optionCButton);
        quizCard.add(Box.createRigidArea(new Dimension(0, 14)));
        quizCard.add(optionDButton);

        previousButton = createFooterButton("Previous", new Color(224, 231, 239), new Color(24, 39, 58));
        previousButton.addActionListener(e -> moveToQuestion(currentIndex - 1));

        nextButton = createFooterButton("Next", new Color(23, 111, 235), Color.WHITE);
        nextButton.addActionListener(e -> moveToQuestion(currentIndex + 1));

        submitButton = createFooterButton("Submit Quiz", new Color(16, 185, 129), Color.WHITE);
        submitButton.addActionListener(e -> submitQuiz());

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(new Color(95, 109, 126));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(statusLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(previousButton);
        actions.add(nextButton);
        actions.add(submitButton);
        footer.add(actions, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);
        main.add(quizCard, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);
        return main;
    }

    private JButton createFooterButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return button;
    }

    private JRadioButton createOptionButton() {
        JRadioButton button = new JRadioButton();
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setBackground(new Color(247, 249, 252));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(221, 229, 237)),
            new EmptyBorder(14, 16, 14, 16)
        ));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        button.addActionListener(e -> saveCurrentAnswer());
        return button;
    }

    private List<Question> loadQuestions() {
        List<Question> questionList = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id, question_text, option_a, option_b, option_c, option_d, correct_option FROM questions ORDER BY id ASC"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                questionList.add(new Question(
                    rs.getInt("id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_option")
                ));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
        }

        return questionList;
    }

    private void moveToQuestion(int newIndex) {
        if (newIndex < 0 || newIndex >= questions.size()) {
            return;
        }

        saveCurrentAnswer();
        currentIndex = newIndex;
        Question question = questions.get(currentIndex);

        questionCountLabel.setText("Question " + (currentIndex + 1) + " of " + questions.size());
        questionTextLabel.setText("<html><body style='width:620px'>" + question.text + "</body></html>");
        optionAButton.setText("A. " + question.optionA);
        optionBButton.setText("B. " + question.optionB);
        optionCButton.setText("C. " + question.optionC);
        optionDButton.setText("D. " + question.optionD);

        optionsGroup.clearSelection();
        String selectedOption = selectedAnswers[currentIndex];
        if ("A".equals(selectedOption)) {
            optionAButton.setSelected(true);
        } else if ("B".equals(selectedOption)) {
            optionBButton.setSelected(true);
        } else if ("C".equals(selectedOption)) {
            optionCButton.setSelected(true);
        } else if ("D".equals(selectedOption)) {
            optionDButton.setSelected(true);
        }

        previousButton.setEnabled(currentIndex > 0);
        nextButton.setEnabled(currentIndex < questions.size() - 1);
        updateStatus();
    }

    private void saveCurrentAnswer() {
        if (questions.isEmpty()) {
            return;
        }

        if (optionAButton.isSelected()) {
            selectedAnswers[currentIndex] = "A";
        } else if (optionBButton.isSelected()) {
            selectedAnswers[currentIndex] = "B";
        } else if (optionCButton.isSelected()) {
            selectedAnswers[currentIndex] = "C";
        } else if (optionDButton.isSelected()) {
            selectedAnswers[currentIndex] = "D";
        }

        updateStatus();
    }

    private void updateStatus() {
        int answered = 0;
        for (String answer : selectedAnswers) {
            if (answer != null) {
                answered++;
            }
        }

        progressBar.setMaximum(Math.max(questions.size(), 1));
        progressBar.setValue(answered);
        progressBar.setString(answered + " / " + questions.size() + " answered");
        statusLabel.setText("You have answered " + answered + " of " + questions.size() + " questions");

        if (answered == questions.size() && questions.size() > 0) {
            progressPillLabel.setText("Ready to submit");
            progressPillLabel.setBackground(new Color(220, 252, 231));
            progressPillLabel.setForeground(new Color(21, 128, 61));
        } else {
            progressPillLabel.setText("Quiz in progress");
            progressPillLabel.setBackground(new Color(230, 240, 255));
            progressPillLabel.setForeground(new Color(23, 111, 235));
        }
    }

    private void submitQuiz() {
        if (questions.isEmpty()) {
            return;
        }

        saveCurrentAnswer();

        int unanswered = 0;
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswers[i] == null) {
                unanswered++;
                continue;
            }

            if (selectedAnswers[i].equalsIgnoreCase(questions.get(i).correctOption)) {
                score++;
            }
        }

        if (unanswered > 0) {
            int choice = JOptionPane.showConfirmDialog(
                this,
                "You still have " + unanswered + " unanswered questions. Submit anyway?",
                "Confirm Submission",
                JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO quiz_results (student_email, score, total_questions) VALUES (?, ?, ?)"
             )) {

            ps.setString(1, email);
            ps.setInt(2, score);
            ps.setInt(3, questions.size());
            ps.executeUpdate();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Submit Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "Quiz submitted successfully.\nScore: " + score + " / " + questions.size(),
            "Quiz Result",
            JOptionPane.INFORMATION_MESSAGE
        );

        new LoginFrame();
        dispose();
    }

    private void showEmptyState() {
        questionCountLabel.setText("No questions available yet");
        questionTextLabel.setText("<html><body style='width:620px'>An admin needs to add questions before you can start the quiz.</body></html>");
        optionAButton.setVisible(false);
        optionBButton.setVisible(false);
        optionCButton.setVisible(false);
        optionDButton.setVisible(false);
        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        submitButton.setEnabled(false);
        progressBar.setMaximum(1);
        progressBar.setValue(0);
        progressBar.setString("0 / 0 answered");
        progressPillLabel.setText("Waiting for quiz content");
        progressPillLabel.setBackground(new Color(255, 247, 237));
        progressPillLabel.setForeground(new Color(180, 83, 9));
        statusLabel.setText("Ask an admin to add questions first");
    }

    private static class Question {
        private final String text;
        private final String optionA;
        private final String optionB;
        private final String optionC;
        private final String optionD;
        private final String correctOption;

        private Question(int id, String text, String optionA, String optionB, String optionC, String optionD, String correctOption) {
            this.text = text;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.correctOption = correctOption;
        }
    }
}
