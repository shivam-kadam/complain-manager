import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserComplaintManagement extends JFrame {
    JTable complaintTable;
    JButton btnUpdateComplaint, btnCancel;
    int userId;

    public UserComplaintManagement(int userId) {
        this.userId = userId;
        setTitle("User - Manage Complaints");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(225, 240, 255));
        add(panel);

        JLabel heading = new JLabel("Your Complaints");
        heading.setFont(new Font("Verdana", Font.BOLD, 24));
        heading.setForeground(new Color(0, 51, 102));
        heading.setBounds(250, 30, 300, 30);
        panel.add(heading);

        String[] columnNames = { "Complaint ID", "Title", "Description", "Status" };
        Object[][] data = getUserComplaintData();
        complaintTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(complaintTable);
        scrollPane.setBounds(50, 80, 700, 300);
        panel.add(scrollPane);

        btnUpdateComplaint = new JButton("Update Complaint");
        btnUpdateComplaint.setBounds(250, 400, 160, 35);
        btnUpdateComplaint.setBackground(new Color(0, 102, 204));
        btnUpdateComplaint.setForeground(Color.white);
        btnUpdateComplaint.setFocusPainted(false);
        panel.add(btnUpdateComplaint);

        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(430, 400, 100, 35);
        btnCancel.setBackground(new Color(204, 0, 0));
        btnCancel.setForeground(Color.white);
        btnCancel.setFocusPainted(false);
        panel.add(btnCancel);

        btnUpdateComplaint.addActionListener(e -> updateComplaintDetails());
        btnCancel.addActionListener(e -> {
            dispose();
            new UserDashboard(userId);
        });

        setVisible(true);
    }

    private Object[][] getUserComplaintData() {
        Vector<Object[]> rows = new Vector<>();

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager", "root", "root");
             PreparedStatement stmt = conn.prepareStatement("SELECT complaint_id, title, description, status FROM complaints WHERE user_id = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getInt("complaint_id");
                row[1] = rs.getString("title");
                row[2] = rs.getString("description");
                row[3] = rs.getString("status");
                rows.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching complaints.");
        }

        Object[][] data = new Object[rows.size()][4];
        for (int i = 0; i < rows.size(); i++) {
            data[i] = rows.get(i);
        }
        return data;
    }

    private void updateComplaintDetails() {
        int selectedRow = complaintTable.getSelectedRow();
        if (selectedRow != -1) {
            int complaintId = (int) complaintTable.getValueAt(selectedRow, 0);
            String currentDesc = (String) complaintTable.getValueAt(selectedRow, 2);

            String newDesc = JOptionPane.showInputDialog(this, "Enter new description:", currentDesc);
            if (newDesc != null && !newDesc.trim().isEmpty()) {
                try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager", "root", "root");
                     PreparedStatement stmt = conn.prepareStatement("UPDATE complaints SET description = ? WHERE complaint_id = ? AND user_id = ?")) {

                    stmt.setString(1, newDesc);
                    stmt.setInt(2, complaintId);
                    stmt.setInt(3, userId);
                    int rowsUpdated = stmt.executeUpdate();

                    if (rowsUpdated > 0) {
                        JOptionPane.showMessageDialog(this, "Complaint updated successfully!");
                        refreshComplaintTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update. Make sure this complaint belongs to you.");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error updating complaint.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a complaint to update.");
        }
    }

    private void refreshComplaintTable() {
        Object[][] updatedData = getUserComplaintData();
        String[] columnNames = { "Complaint ID", "Title", "Description", "Status" };
        complaintTable.setModel(new javax.swing.table.DefaultTableModel(updatedData, columnNames));
    }

    public static void main(String[] args) {
        new UserComplaintManagement(1);
    }
}
