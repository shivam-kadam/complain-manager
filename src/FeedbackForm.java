import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FeedbackForm extends JFrame {
    private int complaintId;
    private JTextArea feedbackArea;
    private JComboBox<Integer> ratingComboBox;

    public FeedbackForm(int complaintId) {
        this.complaintId = complaintId;

        setTitle("Provide Feedback");
        setSize(450, 350);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color lightBg = new Color(240, 248, 255); // Light Blue Background
        Color primaryColor = new Color(0, 51, 102); // Deep Blue
        Color buttonBlue = new Color(0, 102, 204);  // Vivid Blue Button Color
        Color textColor = Color.white;  // White text color
        Color hoverColor = new Color(0, 87, 153); // Hover color for buttons

        Font customFont = new Font("Segoe UI", Font.PLAIN, 14);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(lightBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel lblRating = new JLabel("Rating (1 to 5):");
        lblRating.setForeground(primaryColor);
        lblRating.setFont(customFont);
        ratingComboBox = new JComboBox<>();
        for (int i = 1; i <= 5; i++) {
            ratingComboBox.addItem(i);
        }
        ratingComboBox.setFont(customFont);

        JLabel lblFeedback = new JLabel("Feedback:");
        lblFeedback.setForeground(primaryColor);
        lblFeedback.setFont(customFont);
        feedbackArea = new JTextArea(5, 20);
        feedbackArea.setFont(customFont);
        feedbackArea.setWrapStyleWord(true);
        feedbackArea.setLineWrap(true);
        feedbackArea.setBorder(BorderFactory.createLineBorder(primaryColor, 1));
        JScrollPane scrollPane = new JScrollPane(feedbackArea);

        JButton btnSubmit = new JButton("Submit Feedback");
        btnSubmit.setBackground(buttonBlue);
        btnSubmit.setForeground(textColor);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setFont(customFont);
        btnSubmit.setBorder(BorderFactory.createLineBorder(buttonBlue, 2));

        btnSubmit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSubmit.setBackground(hoverColor);  // Hover effect
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSubmit.setBackground(buttonBlue);  // Revert to original
            }
        });

        btnSubmit.addActionListener(e -> submitFeedback());

        // Layout the components in the panel
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(lblRating, gbc);

        gbc.gridx = 1;
        panel.add(ratingComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(lblFeedback, gbc);

        gbc.gridx = 1;
        panel.add(scrollPane, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(btnSubmit, gbc);

        // Add the panel to the frame
        add(panel, BorderLayout.CENTER);

        // Set visibility
        setVisible(true);
    }

    private void submitFeedback() {
        String feedback = feedbackArea.getText();
        int rating = (Integer) ratingComboBox.getSelectedItem();

        if (feedback.isEmpty() || rating == 0) {
            JOptionPane.showMessageDialog(this, "Please provide both feedback and rating.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("UPDATE complaints SET feedback = ?, rating = ? WHERE complaint_id = ?")) {

            stmt.setString(1, feedback);
            stmt.setInt(2, rating);
            stmt.setInt(3, complaintId);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Feedback submitted successfully!");
            dispose();  // Close the form after submitting
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting feedback.");
        }
    }

    public static void main(String[] args) {
        new FeedbackForm(1);  // Example with complaintId 1
    }
}
