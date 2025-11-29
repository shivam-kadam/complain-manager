import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private int adminId;

    public AdminDashboard(int adminId) {
        this.adminId = adminId;

        setTitle("Admin Dashboard - Complaint Management System");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(225, 240, 255));
        panel.setBounds(0, 0, 600, 400);
        add(panel);

        JLabel heading = new JLabel("Admin Dashboard");
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(new Color(0, 51, 102));
        heading.setBounds(180, 30, 300, 30);
        panel.add(heading);

        JButton btnManageComplaints = new JButton("Manage Complaints");
        btnManageComplaints.setBounds(180, 100, 240, 40);
        btnManageComplaints.setBackground(new Color(0, 102, 204));
        btnManageComplaints.setForeground(Color.white);
        btnManageComplaints.setFocusPainted(false);
        panel.add(btnManageComplaints);

        btnManageComplaints.addActionListener(e -> {
            dispose();
            new AdminComplaintManagement(adminId).setVisible(true);
        });

        JButton btnGenerateReports = new JButton("Generate Reports");
        btnGenerateReports.setBounds(180, 160, 240, 40);
        btnGenerateReports.setBackground(new Color(0, 102, 204));
        btnGenerateReports.setForeground(Color.white);
        btnGenerateReports.setFocusPainted(false);
        panel.add(btnGenerateReports);

        btnGenerateReports.addActionListener(e -> {
            dispose();
            new AdminReports(adminId).setVisible(true);
        });

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBounds(180, 220, 240, 40);
        btnLogout.setBackground(new Color(255, 100, 100));
        btnLogout.setForeground(Color.white);
        btnLogout.setFocusPainted(false);
        panel.add(btnLogout);

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginForm().setVisible(true);
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new AdminDashboard(1);
    }
}
