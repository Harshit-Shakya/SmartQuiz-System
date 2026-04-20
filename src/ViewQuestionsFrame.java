import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewQuestionsFrame extends JFrame {

    private final DefaultTableModel tableModel;
    private final JTable table;

    ViewQuestionsFrame() {
        setTitle("View Questions");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JLabel title = new JLabel("Question Bank");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(new Color(24, 39, 58));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel subtitle = UIStyles.createPageSubtitle("Review, update, and remove quiz questions from the active bank.");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new String[] {"ID", "Question", "A", "B", "C", "D", "Correct"},
            0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshButton.addActionListener(e -> loadQuestions());
        JButton editButton = new JButton("Edit Selected");
        editButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        editButton.addActionListener(e -> editSelectedQuestion());
        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deleteButton.addActionListener(e -> deleteSelectedQuestion());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(refreshButton);
        actions.add(editButton);
        actions.add(deleteButton);
        root.add(actions, BorderLayout.SOUTH);

        loadQuestions();
        setVisible(true);
    }

    private void loadQuestions() {
        tableModel.setRowCount(0);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT id, question_text, option_a, option_b, option_c, option_d, correct_option FROM questions ORDER BY id DESC"
             );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[] {
                    rs.getInt("id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_option")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedQuestion() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a question to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new EditQuestionFrame(
            (Integer) tableModel.getValueAt(selectedRow, 0),
            String.valueOf(tableModel.getValueAt(selectedRow, 1)),
            String.valueOf(tableModel.getValueAt(selectedRow, 2)),
            String.valueOf(tableModel.getValueAt(selectedRow, 3)),
            String.valueOf(tableModel.getValueAt(selectedRow, 4)),
            String.valueOf(tableModel.getValueAt(selectedRow, 5)),
            String.valueOf(tableModel.getValueAt(selectedRow, 6)),
            this::loadQuestions
        );
    }

    private void deleteSelectedQuestion() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a question to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int questionId = (Integer) tableModel.getValueAt(selectedRow, 0);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM questions WHERE id = ?")) {

            ps.setInt(1, questionId);
            ps.executeUpdate();
            loadQuestions();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
