import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TrackComplaintStatus extends JFrame {
    JComboBox<String> complaintIdCombo;
    JButton btnTrackStatus, btnBack;
    JLabel lblStatus;
    int userId;
    Map<String, Integer> complaintTitleToIdMap = new HashMap<>();

    public TrackComplaintStatus(int userId) {
        this.userId = userId;

        // Theme colors
        Color primaryColor = new Color(0, 51, 102); // Deep blue
        Color buttonBlue = new Color(0, 102, 204);  // Primary button
        Color lightBg = new Color(240, 248, 255);   // Soft background
        Color softRed = new Color(255, 77, 77);     // For cancel/back

        setTitle("Track Complaint Status - Complaint Management System");
        setSize(600, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(lightBg);
        panel.setBounds(0, 0, 600, 400);
        add(panel);

        JLabel heading = new JLabel("Track Complaint Status");
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(primaryColor);
        heading.setBounds(150, 30, 300, 30);
        panel.add(heading);

        JLabel lblComplaintId = new JLabel("Select Complaint:");
        lblComplaintId.setBounds(100, 100, 160, 30);
        lblComplaintId.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblComplaintId.setForeground(primaryColor);
        panel.add(lblComplaintId);

        complaintIdCombo = new JComboBox<>();
        complaintIdCombo.setBounds(270, 100, 180, 30);
        complaintIdCombo.setBackground(Color.white);
        complaintIdCombo.setBorder(BorderFactory.createLineBorder(buttonBlue));
        panel.add(complaintIdCombo);

        btnTrackStatus = new JButton("Track Status");
        btnTrackStatus.setBounds(180, 160, 240, 40);
        btnTrackStatus.setBackground(buttonBlue);
        btnTrackStatus.setForeground(Color.white);
        btnTrackStatus.setFocusPainted(false);
        panel.add(btnTrackStatus);

        lblStatus = new JLabel("Status: ");
        lblStatus.setBounds(100, 220, 450, 30);
        lblStatus.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblStatus.setForeground(primaryColor);
        panel.add(lblStatus);

        btnBack = new JButton("Back");
        btnBack.setBounds(220, 270, 160, 40);
        btnBack.setBackground(softRed);
        btnBack.setForeground(Color.white);
        btnBack.setFocusPainted(false);
        panel.add(btnBack);

        btnTrackStatus.addActionListener(e -> trackStatus());
        btnBack.addActionListener(e -> goBackToUserDashboard());

        loadComplaintTitles();
        setVisible(true);
    }

    private void loadComplaintTitles() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("SELECT complaint_id, title FROM complaints WHERE user_id = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int complaintId = rs.getInt("complaint_id");
                String title = rs.getString("title");
                complaintTitleToIdMap.put(title, complaintId);
                complaintIdCombo.addItem(title);
            }

            if (complaintIdCombo.getItemCount() == 0) {
                complaintIdCombo.addItem("No Complaints Found");
                btnTrackStatus.setEnabled(false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load complaint titles.");
        }
    }

    private void trackStatus() {
        String selectedTitle = (String) complaintIdCombo.getSelectedItem();

        if (selectedTitle == null || selectedTitle.equals("No Complaints Found")) {
            JOptionPane.showMessageDialog(this, "Please select a valid complaint.");
            return;
        }

        Integer complaintId = complaintTitleToIdMap.get(selectedTitle);
        if (complaintId == null) {
            JOptionPane.showMessageDialog(this, "Complaint not found.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("SELECT status FROM complaints WHERE complaint_id = ? AND user_id = ?")) {

            stmt.setInt(1, complaintId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                lblStatus.setText("Status: " + status);
            } else {
                lblStatus.setText("Status: Not found");
                JOptionPane.showMessageDialog(this, "Complaint not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error retrieving status.");
        }
    }

    private void goBackToUserDashboard() {
        dispose();
        new UserDashboard(userId).setVisible(true);
    }

    public static void main(String[] args) {
        new TrackComplaintStatus(1);
    }
}
