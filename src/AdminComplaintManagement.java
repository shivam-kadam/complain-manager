import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class AdminComplaintManagement extends JFrame {
    JTable complaintTable;
    JButton btnUpdateStatus, btnAssignTask, btnCancel;
    int adminId;

    public AdminComplaintManagement(int adminId) {
        this.adminId = adminId;
        setTitle("Admin - Manage Complaints");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Color bgColor = new Color(240, 248, 255);
        Color primaryColor = new Color(0, 51, 102);
        Color btnColor = new Color(0, 102, 204);
        Color cancelColor = new Color(255, 77, 77);

        JLabel heading = new JLabel("Manage Complaints", SwingConstants.CENTER);
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(primaryColor);
        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(bgColor);
        headingPanel.add(heading, BorderLayout.CENTER);
        add(headingPanel, BorderLayout.NORTH);

        String[] columnNames = { "Complaint ID", "Title", "Description", "Status", "Assigned To" };
        Object[][] data = getComplaintData();
        complaintTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        add(scrollPane, BorderLayout.CENTER);

        btnUpdateStatus = new JButton("Update Status");
        btnAssignTask = new JButton("Assign Task");
        btnCancel = new JButton("Cancel");

        btnUpdateStatus.setBackground(btnColor);
        btnUpdateStatus.setForeground(Color.white);
        btnUpdateStatus.setFocusPainted(false);

        btnAssignTask.setBackground(btnColor);
        btnAssignTask.setForeground(Color.white);
        btnAssignTask.setFocusPainted(false);

        btnCancel.setBackground(cancelColor);
        btnCancel.setForeground(Color.white);
        btnCancel.setFocusPainted(false);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(bgColor);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 10));
        buttonPanel.add(btnUpdateStatus);
        buttonPanel.add(btnAssignTask);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);

        btnUpdateStatus.addActionListener(e -> updateComplaintStatus());
        btnAssignTask.addActionListener(e -> assignTaskToComplaint());
        btnCancel.addActionListener(e -> {
            dispose();
            new AdminDashboard(adminId).setVisible(true);
        });

        setVisible(true);
    }

    private Object[][] getComplaintData() {
        Vector<Object[]> rows = new Vector<>();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT complaint_id, title, description, status, " +
                             "IFNULL((SELECT username FROM admins WHERE admin_id = assigned_to_admin), 'Unassigned') AS assigned_to " +
                             "FROM complaints")) {

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getInt("complaint_id");
                row[1] = rs.getString("title");
                row[2] = rs.getString("description");
                row[3] = rs.getString("status");
                row[4] = rs.getString("assigned_to");
                rows.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching complaint data.");
        }

        Object[][] data = new Object[rows.size()][5];
        for (int i = 0; i < rows.size(); i++) {
            data[i] = rows.get(i);
        }
        return data;
    }

    private void updateComplaintStatus() {
        int selectedRow = complaintTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to update.");
            return;
        }

        int complaintId = (int) complaintTable.getValueAt(selectedRow, 0);


        String[] statuses = { "Pending", "In Progress", "Resolved", "Rejected" };
        String newStatus = (String) JOptionPane.showInputDialog(this, "Select new status:", "Update Status",
                JOptionPane.PLAIN_MESSAGE, null, statuses, statuses[0]);

        if (newStatus != null && !newStatus.isEmpty()) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root")) {

                PreparedStatement stmt = conn.prepareStatement("UPDATE complaints SET status = ? WHERE complaint_id = ?");
                stmt.setString(1, newStatus);
                stmt.setInt(2, complaintId);
                stmt.executeUpdate();

                PreparedStatement userStmt = conn.prepareStatement("SELECT user_id FROM complaints WHERE complaint_id = ?");
                userStmt.setInt(1, complaintId);
                ResultSet rs = userStmt.executeQuery();

                if (rs.next()) {
                    int userId = rs.getInt("user_id");

                    String message = "Your complaint #" + complaintId + " status updated to '" + newStatus + "'";
                    PreparedStatement notifyStmt = conn.prepareStatement("INSERT INTO notifications (user_id, message) VALUES (?, ?)");
                    notifyStmt.setInt(1, userId);
                    notifyStmt.setString(2, message);
                    notifyStmt.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Complaint status updated and user notified.");
                refreshTable();

            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error updating complaint status.");
            }
        }
    }



    private void assignTaskToComplaint() {
        int selectedRow = complaintTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint to assign.");
            return;
        }

        int complaintId = (int) complaintTable.getValueAt(selectedRow, 0);
        String[] admins = getAdminList();

        String selectedAdmin = (String) JOptionPane.showInputDialog(this, "Select admin to assign task:", "Assign Task",
                JOptionPane.PLAIN_MESSAGE, null, admins, admins[0]);

        if (selectedAdmin != null) {
            try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
                 PreparedStatement stmt = conn.prepareStatement("UPDATE complaints SET assigned_to_admin = (SELECT admin_id FROM admins WHERE username = ?) WHERE complaint_id = ?")) {

                stmt.setString(1, selectedAdmin);
                stmt.setInt(2, complaintId);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Task assigned successfully.");
                refreshTable();
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error assigning task.");
            }
        }
    }

    private String[] getAdminList() {
        Vector<String> adminNames = new Vector<>();
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT username FROM admins")) {

            while (rs.next()) {
                adminNames.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return adminNames.toArray(new String[0]);
    }

    private void refreshTable() {
        String[] columnNames = { "Complaint ID", "Title", "Description", "Status", "Assigned To" };
        Object[][] updatedData = getComplaintData();
        complaintTable.setModel(new javax.swing.table.DefaultTableModel(updatedData, columnNames));
    }

    public static void main(String[] args) {
        new AdminComplaintManagement(1);
    }
}
