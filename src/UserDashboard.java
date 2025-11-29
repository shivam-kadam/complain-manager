import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserDashboard extends JFrame {
    int userId;

    public UserDashboard(int userId) {
        this.userId = userId;

        // Theme colors
        Color primaryColor = new Color(0, 51, 102); // Deep blue
        Color buttonBlue = new Color(0, 102, 204);  // Primary button color
        Color lightBg = new Color(240, 248, 255);   // Soft background color
        Color redButton = new Color(255, 100, 100);  // Red button color for logout

        setTitle("User Dashboard - Complain Management System");
        setSize(600, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(lightBg); // Light blue background
        panel.setBounds(0, 0, 600, 450);
        add(panel);

        JLabel heading = new JLabel("User Dashboard");
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(primaryColor); // Deep Blue text for heading
        heading.setBounds(180, 30, 300, 30);
        panel.add(heading);

        JButton btnTrackStatus = new JButton("Track Complaint Status");
        btnTrackStatus.setBounds(200, 90, 200, 40);
        btnTrackStatus.setBackground(buttonBlue);
        btnTrackStatus.setForeground(Color.white);
        btnTrackStatus.setFocusPainted(false);
        panel.add(btnTrackStatus);

        btnTrackStatus.addActionListener(e -> new TrackComplaintStatus(userId));

        JButton btnSubmitComplaint = new JButton("Submit Complaint");
        btnSubmitComplaint.setBounds(200, 150, 200, 40);
        btnSubmitComplaint.setBackground(buttonBlue);
        btnSubmitComplaint.setForeground(Color.white);
        btnSubmitComplaint.setFocusPainted(false);
        panel.add(btnSubmitComplaint);

        btnSubmitComplaint.addActionListener(e -> new SubmitComplaintForm(userId));

        JButton btnViewReports = new JButton("View Previous Complaints");
        btnViewReports.setBounds(200, 210, 200, 40);
        btnViewReports.setBackground(buttonBlue);
        btnViewReports.setForeground(Color.white);
        btnViewReports.setFocusPainted(false);
        panel.add(btnViewReports);

        btnViewReports.addActionListener(e -> showPreviousComplaints());

        // Logout Button
        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(200, 270, 200, 40);
        btnLogout.setBackground(redButton); // Red color for logout
        btnLogout.setForeground(Color.white);
        btnLogout.setFocusPainted(false);
        panel.add(btnLogout);

        btnLogout.addActionListener(e -> logout());

        checkNotifications();

        setVisible(true);
    }

    private void showPreviousComplaints() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("SELECT complaint_id, title, status, date_submitted, feedback, rating FROM complaints WHERE user_id = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            JPanel complaintsPanel = new JPanel();
            complaintsPanel.setLayout(new BoxLayout(complaintsPanel, BoxLayout.Y_AXIS));
            complaintsPanel.setBackground(new Color(240, 248, 255)); // Light blue

            boolean found = false;
            while (rs.next()) {
                found = true;
                int complaintId = rs.getInt("complaint_id");
                String title = rs.getString("title");
                String status = rs.getString("status");
                Timestamp date = rs.getTimestamp("date_submitted");
                String feedback = rs.getString("feedback");
                int rating = rs.getInt("rating");

                JPanel card = new JPanel();
                card.setLayout(new BorderLayout());
                card.setBorder(BorderFactory.createLineBorder(new Color(0, 51, 102), 2)); // Deep blue
                card.setBackground(Color.white);
                card.setMaximumSize(new Dimension(500, 160));
                card.setPreferredSize(new Dimension(500, 160));

                StringBuilder complaintText = new StringBuilder();
                complaintText.append("Complaint ID: ").append(complaintId)
                        .append("\nTitle: ").append(title)
                        .append("\nStatus: ").append(status)
                        .append("\nDate: ").append(date);

                if (feedback != null && !feedback.trim().isEmpty()) {
                    complaintText.append("\n\nYour Rating: ").append(rating)
                            .append("\nFeedback: ").append(feedback);
                }

                JTextArea info = new JTextArea(complaintText.toString());
                info.setEditable(false);
                info.setBackground(Color.white);
                info.setForeground(new Color(0, 51, 102)); // Deep blue text
                info.setFont(new Font("SansSerif", Font.PLAIN, 13));
                info.setLineWrap(true);
                info.setWrapStyleWord(true);

                card.add(info, BorderLayout.CENTER);

                if ("Resolved".equalsIgnoreCase(status) && (feedback == null || feedback.trim().isEmpty())) {
                    JButton btnFeedback = new JButton("Provide Feedback");
                    btnFeedback.setBackground(new Color(0, 102, 204)); // Button blue
                    btnFeedback.setForeground(Color.white);
                    btnFeedback.setFocusPainted(false);

                    btnFeedback.addActionListener(e -> {
                        SwingUtilities.invokeLater(() -> {
                            FeedbackForm form = new FeedbackForm(complaintId);
                            form.setAlwaysOnTop(true);
                            form.setVisible(true);
                            form.toFront();
                            form.requestFocus();
                        });
                    });

                    card.add(btnFeedback, BorderLayout.SOUTH);
                }

                complaintsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // spacing
                complaintsPanel.add(card);
            }

            if (!found) {
                JOptionPane.showMessageDialog(this, "No complaints found.");
            } else {
                JFrame complaintFrame = new JFrame("Previous Complaints");
                complaintFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                complaintFrame.setSize(600, 400);
                complaintFrame.setLocationRelativeTo(this);

                JScrollPane scrollPane = new JScrollPane(complaintsPanel);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

                complaintFrame.add(scrollPane);
                complaintFrame.setVisible(true);
            }


        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error retrieving previous complaints.");
        }
    }


    private void checkNotifications() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("SELECT id, message FROM notifications WHERE user_id = ? AND is_read = false")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder messageBuilder = new StringBuilder();
            Vector<Integer> notificationIds = new Vector<>();

            while (rs.next()) {
                messageBuilder.append("• ").append(rs.getString("message")).append("\n");
                notificationIds.add(rs.getInt("id"));
            }

            if (messageBuilder.length() > 0) {
                JOptionPane.showMessageDialog(this, messageBuilder.toString(), "New Notifications", JOptionPane.INFORMATION_MESSAGE);

                for (int id : notificationIds) {
                    try (PreparedStatement updateStmt = conn.prepareStatement("UPDATE notifications SET is_read = true WHERE id = ?")) {
                        updateStmt.setInt(1, id);
                        updateStmt.executeUpdate();
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginForm();
        }
    }

    public static void main(String[] args) {
        new UserDashboard(1);
    }
}
