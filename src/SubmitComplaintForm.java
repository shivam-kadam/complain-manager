import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SubmitComplaintForm extends JFrame {
    JTextField txtTitle;
    JTextArea txtDescription;
    JButton btnSubmit, btnBack;
    int userId;

    public SubmitComplaintForm(int userId) {
        this.userId = userId;

        Color primaryColor = new Color(0, 51, 102);      // Deep Blue
        Color buttonBlue = new Color(0, 102, 204);       // Button Blue
        Color lightBg = new Color(240, 248, 255);        // Light Blue Background
        Color lightRed = new Color(255, 102, 102);       // Light Red

        setTitle("Submit Complaint");
        setSize(600, 450);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(lightBg);
        panel.setBounds(0, 0, 600, 450);
        add(panel);

        JLabel heading = new JLabel("Submit a Complaint");
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(primaryColor);
        heading.setBounds(170, 30, 300, 30);
        panel.add(heading);

        JLabel lblTitle = new JLabel("Complaint Title:");
        lblTitle.setBounds(120, 100, 120, 25);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTitle.setForeground(primaryColor);
        panel.add(lblTitle);

        txtTitle = new JTextField();
        txtTitle.setBounds(260, 100, 200, 30);
        txtTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtTitle.setBackground(Color.white);
        txtTitle.setForeground(primaryColor);
        txtTitle.setBorder(BorderFactory.createLineBorder(buttonBlue));
        panel.add(txtTitle);

        JLabel lblDesc = new JLabel("Description:");
        lblDesc.setBounds(120, 150, 120, 25);
        lblDesc.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblDesc.setForeground(primaryColor);
        panel.add(lblDesc);

        txtDescription = new JTextArea();
        txtDescription.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setForeground(primaryColor);
        txtDescription.setBackground(Color.white);
        txtDescription.setBorder(BorderFactory.createLineBorder(buttonBlue));

        JScrollPane scrollPane = new JScrollPane(txtDescription);
        scrollPane.setBounds(260, 150, 200, 100);
        panel.add(scrollPane);

        btnSubmit = new JButton("Submit Complaint");
        btnSubmit.setBounds(220, 270, 160, 35);
        btnSubmit.setBackground(buttonBlue);
        btnSubmit.setForeground(Color.white);
        btnSubmit.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnSubmit.setFocusPainted(false);
        panel.add(btnSubmit);

        btnSubmit.addActionListener(e -> submitComplaint());

        btnBack = new JButton("Back");
        btnBack.setBounds(220, 320, 160, 35);
        btnBack.setBackground(lightRed);
        btnBack.setForeground(Color.white);
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnBack.setFocusPainted(false);
        panel.add(btnBack);

        btnBack.addActionListener(e -> {
            dispose();
            new UserDashboard(userId);
        });

        setVisible(true);
    }

    void submitComplaint() {
        String title = txtTitle.getText().trim();
        String desc = txtDescription.getText().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO complaints (user_id, title, description, status) VALUES (?, ?, ?, 'Pending')")) {

            stmt.setInt(1, userId);
            stmt.setString(2, title);
            stmt.setString(3, desc);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Complaint submitted successfully!");
            dispose();
            new UserDashboard(userId);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting complaint.");
        }
    }
}
