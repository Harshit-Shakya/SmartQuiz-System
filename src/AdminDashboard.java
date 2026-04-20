import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDashboard extends JFrame implements ActionListener {

    JButton addBtn;
    JButton viewBtn;
    JButton resultBtn;
    JButton logoutBtn;
    JLabel questionsValueLabel;
    JLabel studentsValueLabel;
    JLabel attemptsValueLabel;
    JLabel summaryLabel;

    AdminDashboard() {

        setTitle("SmartQuiz System - Admin Dashboard");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JPanel side = buildSidebar();
        JPanel main = buildMainPanel();

        root.add(side, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            public void windowActivated(WindowEvent e) {
                refreshDashboardStats();
            }
        });

        refreshDashboardStats();
        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(250, 620));
        side.setBackground(new Color(21, 44, 68));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(28, 22, 28, 22));

        JLabel logo = new JLabel("SMARTQUIZ");
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel tag = new JLabel("Admin control center");
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setForeground(new Color(180, 205, 224));
        tag.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        side.add(logo);
        side.add(Box.createRigidArea(new Dimension(0, 6)));
        side.add(tag);
        side.add(Box.createRigidArea(new Dimension(0, 38)));

        addBtn = createSidebarButton("Add Questions");
        viewBtn = createSidebarButton("View Questions");
        resultBtn = createSidebarButton("View Results");
        logoutBtn = createSidebarButton("Logout");

        side.add(addBtn);
        side.add(Box.createRigidArea(new Dimension(0, 14)));
        side.add(viewBtn);
        side.add(Box.createRigidArea(new Dimension(0, 14)));
        side.add(resultBtn);
        side.add(Box.createVerticalGlue());
        side.add(logoutBtn);

        return side;
    }

    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 24));
        main.setBackground(new Color(245, 247, 250));
        main.setBorder(new EmptyBorder(30, 34, 30, 34));

        JPanel hero = new JPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBackground(new Color(255, 255, 255));
        hero.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Welcome back, Admin");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(new Color(24, 39, 58));

        JLabel sub = new JLabel("Manage questions, monitor progress, and keep the quiz platform organized.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        sub.setForeground(new Color(95, 109, 126));

        summaryLabel = new JLabel("Live system summary will appear here.");
        summaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        summaryLabel.setForeground(new Color(23, 111, 235));

        hero.add(title);
        hero.add(Box.createRigidArea(new Dimension(0, 10)));
        hero.add(sub);
        hero.add(Box.createRigidArea(new Dimension(0, 12)));
        hero.add(summaryLabel);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 18, 0));
        statsPanel.setOpaque(false);
        questionsValueLabel = new JLabel("0");
        studentsValueLabel = new JLabel("0");
        attemptsValueLabel = new JLabel("0");
        statsPanel.add(createStatCard(questionsValueLabel, "Total Questions", new Color(37, 99, 235)));
        statsPanel.add(createStatCard(studentsValueLabel, "Students Registered", new Color(5, 150, 105)));
        statsPanel.add(createStatCard(attemptsValueLabel, "Quiz Attempts", new Color(217, 119, 6)));

        JPanel quickActions = new JPanel(new GridLayout(1, 3, 18, 0));
        quickActions.setOpaque(false);
        quickActions.add(createActionCard("Question Bank", "Create and manage quiz questions.", addBtn));
        quickActions.add(createActionCard("Question Review", "Check and inspect existing questions.", viewBtn));
        quickActions.add(createActionCard("Result Reports", "View student performance snapshots.", resultBtn));

        JPanel centerStack = new JPanel();
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));
        centerStack.setOpaque(false);
        centerStack.add(hero);
        centerStack.add(Box.createRigidArea(new Dimension(0, 22)));
        centerStack.add(statsPanel);
        centerStack.add(Box.createRigidArea(new Dimension(0, 22)));
        centerStack.add(quickActions);

        main.add(centerStack, BorderLayout.CENTER);
        return main;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setBackground(new Color(36, 67, 97));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.addActionListener(this);
        return button;
    }

    private JPanel createStatCard(JLabel valueLabel, String label, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        accentBar.setPreferredSize(new Dimension(100, 6));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(new Color(24, 39, 58));

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        textLabel.setForeground(new Color(99, 109, 119));

        card.add(accentBar);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(textLabel);
        return card;
    }

    private void refreshDashboardStats() {
        try (Connection con = DBConnection.getConnection()) {
            int questionCount = fetchCount(con, "SELECT COUNT(*) FROM questions");
            int studentCount = fetchCount(con, "SELECT COUNT(*) FROM users WHERE role = 'student'");
            int attemptCount = fetchCount(con, "SELECT COUNT(*) FROM quiz_results");

            questionsValueLabel.setText(String.valueOf(questionCount));
            studentsValueLabel.setText(String.valueOf(studentCount));
            attemptsValueLabel.setText(String.valueOf(attemptCount));

            summaryLabel.setText(
                "Live summary: "
                    + questionCount + " questions, "
                    + studentCount + " students, "
                    + attemptCount + " recorded attempts."
            );
        } catch (Exception ex) {
            questionsValueLabel.setText("-");
            studentsValueLabel.setText("-");
            attemptsValueLabel.setText("-");
            summaryLabel.setText("Unable to load live dashboard stats right now.");
        }
    }

    private int fetchCount(Connection con, String query) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private JPanel createActionCard(String heading, String description, JButton sourceButton) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headingLabel.setForeground(new Color(24, 39, 58));

        JLabel descLabel = new JLabel("<html><body style='width:220px'>" + description + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(new Color(99, 109, 119));

        JButton openButton = new JButton("Open");
        openButton.setBackground(new Color(23, 111, 235));
        openButton.setForeground(Color.WHITE);
        openButton.setFocusPainted(false);
        openButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        openButton.addActionListener(e -> sourceButton.doClick());

        textPanel.add(headingLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        textPanel.add(descLabel);

        card.add(textPanel, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);
        return card;
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == addBtn) {
            new AddQuestionFrame();
        }

        if (e.getSource() == viewBtn) {
            new ViewQuestionsFrame();
        }

        if (e.getSource() == resultBtn) {
            new ViewResultsFrame();
        }

        if (e.getSource() == logoutBtn) {
            new LoginFrame();
            dispose();
        }
    }
}
