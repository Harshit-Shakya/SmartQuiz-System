import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewResultsFrame extends JFrame {

    private final DefaultTableModel tableModel;
    private final JLabel attemptsValueLabel;
    private final JLabel averageValueLabel;
    private final JLabel bestValueLabel;
    private final JLabel passRateValueLabel;
    private final JLabel latestAttemptLabel;

    ViewResultsFrame() {
        setTitle("View Results");
        setSize(980, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        root.setBackground(new Color(243, 247, 250));
        setContentPane(root);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Student Results Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(24, 39, 58));

        JLabel subtitle = new JLabel("Track recent attempts, compare scores, and review overall quiz performance.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(95, 109, 126));

        latestAttemptLabel = new JLabel("Latest attempt: No submissions yet");
        latestAttemptLabel.setOpaque(true);
        latestAttemptLabel.setBackground(new Color(230, 240, 255));
        latestAttemptLabel.setForeground(new Color(23, 111, 235));
        latestAttemptLabel.setBorder(new EmptyBorder(8, 12, 8, 12));
        latestAttemptLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        latestAttemptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        header.add(Box.createRigidArea(new Dimension(0, 16)));
        header.add(latestAttemptLabel);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);

        attemptsValueLabel = new JLabel("0");
        averageValueLabel = new JLabel("0%");
        bestValueLabel = new JLabel("0%");
        passRateValueLabel = new JLabel("0%");

        statsPanel.add(createStatCard("Total Attempts", attemptsValueLabel, new Color(23, 111, 235)));
        statsPanel.add(createStatCard("Average Score", averageValueLabel, new Color(16, 185, 129)));
        statsPanel.add(createStatCard("Best Score", bestValueLabel, new Color(245, 158, 11)));
        statsPanel.add(createStatCard("Pass Rate", passRateValueLabel, new Color(168, 85, 247)));

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(statsPanel, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[] {"ID", "Student Email", "Score", "Total", "Percent", "Status", "Submitted At"},
            0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 235, 240));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(221, 229, 237)));
        root.add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Results");
        refreshButton.setBackground(new Color(23, 111, 235));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.addActionListener(e -> loadResults());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(refreshButton);
        root.add(footer, BorderLayout.SOUTH);

        loadResults();
        setVisible(true);
    }

    private JPanel createStatCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        accentBar.setPreferredSize(new Dimension(120, 6));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(new Color(24, 39, 58));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel textLabel = new JLabel(labelText);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textLabel.setForeground(new Color(99, 109, 119));
        textLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(accentBar);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(textLabel);
        return card;
    }

    private void loadResults() {
        tableModel.setRowCount(0);

        int totalAttempts = 0;
        double percentageSum = 0;
        double bestPercentage = 0;
        int passCount = 0;
        String latestAttemptText = "Latest attempt: No submissions yet";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id, student_email, score, total_questions, submitted_at FROM quiz_results ORDER BY submitted_at DESC"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int score = rs.getInt("score");
                int totalQuestions = rs.getInt("total_questions");
                double percentage = totalQuestions == 0 ? 0 : (score * 100.0) / totalQuestions;
                String status = percentage >= 40 ? "Pass" : "Needs Review";

                if (totalAttempts == 0) {
                    latestAttemptText =
                        "Latest attempt: " + rs.getString("student_email")
                            + " scored " + score + "/" + totalQuestions
                            + " on " + rs.getTimestamp("submitted_at");
                }

                totalAttempts++;
                percentageSum += percentage;
                bestPercentage = Math.max(bestPercentage, percentage);
                if (percentage >= 40) {
                    passCount++;
                }

                tableModel.addRow(new Object[] {
                    rs.getInt("id"),
                    rs.getString("student_email"),
                    score,
                    totalQuestions,
                    String.format("%.1f%%", percentage),
                    status,
                    rs.getTimestamp("submitted_at")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        attemptsValueLabel.setText(String.valueOf(totalAttempts));
        averageValueLabel.setText(totalAttempts == 0 ? "0%" : String.format("%.1f%%", percentageSum / totalAttempts));
        bestValueLabel.setText(totalAttempts == 0 ? "0%" : String.format("%.1f%%", bestPercentage));
        passRateValueLabel.setText(totalAttempts == 0 ? "0%" : String.format("%.1f%%", (passCount * 100.0) / totalAttempts));
        latestAttemptLabel.setText(latestAttemptText);

        if (totalAttempts == 0) {
            latestAttemptLabel.setBackground(new Color(255, 247, 237));
            latestAttemptLabel.setForeground(new Color(180, 83, 9));
        } else {
            latestAttemptLabel.setBackground(new Color(230, 240, 255));
            latestAttemptLabel.setForeground(new Color(23, 111, 235));
        }
    }
}
