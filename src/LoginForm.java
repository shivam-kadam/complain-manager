import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginForm extends JFrame {
    JTextField txtUsername;
    JPasswordField txtPassword;
    JButton btnLogin, btnRegister;
    JCheckBox chkShowPassword;

    public LoginForm() {
        setTitle("Login - Complain Management System");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(225, 240, 255));
        panel.setBounds(0, 0, 600, 400);
        add(panel);

        JLabel heading = new JLabel("Login");
        heading.setFont(new Font("Verdana", Font.BOLD, 28));
        heading.setForeground(new Color(0, 51, 102));
        heading.setBounds(250, 30, 100, 40);
        panel.add(heading);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(160, 100, 100, 30);
        lblUsername.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblUsername.setForeground(new Color(0, 51, 102));
        panel.add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(270, 100, 150, 30);
        txtUsername.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204)));
        panel.add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(160, 150, 100, 30);
        lblPassword.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblPassword.setForeground(new Color(0, 51, 102));
        panel.add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(270, 150, 150, 30);
        txtPassword.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204)));
        panel.add(txtPassword);

        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setBounds(270, 190, 150, 30);
        chkShowPassword.setFont(new Font("Tahoma", Font.PLAIN, 12));
        chkShowPassword.setBackground(new Color(225, 240, 255)); // Same as panel background
        chkShowPassword.setForeground(new Color(0, 51, 102));
        chkShowPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Toggle password visibility
                if (chkShowPassword.isSelected()) {
                    txtPassword.setEchoChar((char) 0);
                } else {
                    txtPassword.setEchoChar('*');
                }
            }
        });
        panel.add(chkShowPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(160, 220, 120, 35);
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.white);
        btnLogin.setFocusPainted(false);
        panel.add(btnLogin);

        btnRegister = new JButton("Register");
        btnRegister.setBounds(300, 220, 120, 35);
        btnRegister.setBackground(new Color(0, 102, 204));
        btnRegister.setForeground(Color.white);
        btnRegister.setFocusPainted(false);
        panel.add(btnRegister);

        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterForm().setVisible(true);
        });

        setVisible(true);
    }

    void login() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root")) {

            //user
            PreparedStatement userStmt = conn.prepareStatement(
                    "SELECT user_id FROM users WHERE username = ? AND password = ?");
            userStmt.setString(1, username);
            userStmt.setString(2, password);
            ResultSet userRs = userStmt.executeQuery();

            if (userRs.next()) {
                int userId = userRs.getInt("user_id");
                JOptionPane.showMessageDialog(this, "Login successful as User.");
                dispose();
                new UserDashboard(userId).setVisible(true);
                return;
            }

            PreparedStatement adminStmt = conn.prepareStatement(
                    "SELECT admin_id FROM admins WHERE username = ? AND password = ?");
            adminStmt.setString(1, username);
            adminStmt.setString(2, password);
            ResultSet adminRs = adminStmt.executeQuery();

            if (adminRs.next()) {
                int adminId = adminRs.getInt("admin_id");
                JOptionPane.showMessageDialog(this, "Login successful as Admin.");
                dispose();
                new AdminDashboard(adminId).setVisible(true);
                return;
            }


            JOptionPane.showMessageDialog(this, "Invalid username or password.");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database connection error.");
        }
    }

    public static void main(String[] args) {
        new LoginForm();
    }
}
