import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RegisterForm extends JFrame {
    JTextField txtName, txtUsername, txtEmail, txtPhone, txtAddress;
    JPasswordField txtPassword, txtRePassword;
    JButton btnSubmit, btnCancel;
    JRadioButton rbMale, rbFemale, rbOther;
    JCheckBox chkShowPassword;
    JComboBox<String> cbDepartment;
    ButtonGroup genderGroup;

    public RegisterForm() {
        setTitle("Register - Complain Management System");
        setSize(650, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(225, 240, 255));
        panel.setBounds(0, 0, 650, 650);
        add(panel);

        JLabel heading = new JLabel("User Registration");
        heading.setFont(new Font("Verdana", Font.BOLD, 26));
        heading.setForeground(new Color(0, 51, 102));
        heading.setBounds(200, 20, 300, 40);
        panel.add(heading);

        addLabel(panel, "Full Name:", 80);
        txtName = addTextField(panel, 80);

        addLabel(panel, "Username:", 120);
        txtUsername = addTextField(panel, 120);

        addLabel(panel, "Email:", 160);
        txtEmail = addTextField(panel, 160);

        addLabel(panel, "Phone Number:", 200);
        txtPhone = addTextField(panel, 200);

        addLabel(panel, "Address:", 240);
        txtAddress = addTextField(panel, 240);

        addLabel(panel, "Gender:", 280);
        rbMale = new JRadioButton("Male");
        rbFemale = new JRadioButton("Female");
        rbOther = new JRadioButton("Other");
        rbMale.setBounds(270, 280, 70, 25);
        rbFemale.setBounds(350, 280, 80, 25);
        rbOther.setBounds(430, 280, 80, 25);
        genderGroup = new ButtonGroup();
        genderGroup.add(rbMale);
        genderGroup.add(rbFemale);
        genderGroup.add(rbOther);
        panel.add(rbMale);
        panel.add(rbFemale);
        panel.add(rbOther);

        addLabel(panel, "Department:", 320);
        String[] departments = {"IT", "HR", "Administration", "Maintenance", "Other"};
        cbDepartment = new JComboBox<>(departments);
        cbDepartment.setBounds(270, 320, 200, 30);
        panel.add(cbDepartment);

        addLabel(panel, "Password:", 360);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(270, 360, 200, 30);
        txtPassword.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204)));
        panel.add(txtPassword);

        addLabel(panel, "Re-enter Password:", 400);
        txtRePassword = new JPasswordField();
        txtRePassword.setBounds(270, 400, 200, 30);
        txtRePassword.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204)));
        panel.add(txtRePassword);

        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setBounds(270, 440, 200, 25);
        chkShowPassword.setBackground(new Color(225, 240, 255));
        chkShowPassword.setFont(new Font("Tahoma", Font.PLAIN, 13));
        panel.add(chkShowPassword);

        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
                txtRePassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
                txtRePassword.setEchoChar('•');
            }
        });

        btnSubmit = new JButton("Register");
        btnSubmit.setBounds(200, 500, 100, 35);
        btnSubmit.setBackground(new Color(0, 102, 204));
        btnSubmit.setForeground(Color.white);
        btnSubmit.setFocusPainted(false);
        panel.add(btnSubmit);

        btnCancel = new JButton("Cancel");
        btnCancel.setBounds(330, 500, 100, 35);
        btnCancel.setBackground(new Color(204, 0, 0));
        btnCancel.setForeground(Color.white);
        btnCancel.setFocusPainted(false);
        panel.add(btnCancel);

        btnSubmit.addActionListener(e -> register());
        btnCancel.addActionListener(e -> {
            dispose();
            new LoginForm().setVisible(true);
        });

        setVisible(true);
    }

    void addLabel(JPanel panel, String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(150, y, 120, 25);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 14));
        lbl.setForeground(new Color(0, 51, 102));
        panel.add(lbl);
    }

    JTextField addTextField(JPanel panel, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(270, y, 200, 30);
        txt.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204)));
        panel.add(txt);
        return txt;
    }

    boolean isValidEmail(String email) {
        String regex = "^[\\w.-]+@[\\w.-]+\\.\\w{2,}$";
        return email.matches(regex);
    }

    void register() {
        String name = txtName.getText();
        String username = txtUsername.getText();
        String email = txtEmail.getText();
        String phone = txtPhone.getText();
        String address = txtAddress.getText();
        String department = cbDepartment.getSelectedItem().toString();
        String password = new String(txtPassword.getPassword());
        String rePassword = new String(txtRePassword.getPassword());
        String gender = rbMale.isSelected() ? "Male" : rbFemale.isSelected() ? "Female" : rbOther.isSelected() ? "Other" : "";

        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty()
                || password.isEmpty() || rePassword.isEmpty() || gender.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid email format.");
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters long.");
            return;
        }

        if (!password.equals(rePassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3308/complain_manager1", "root", "root");
             PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO users (username, password, full_name, email, phone, address, gender, department) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, name);
            stmt.setString(4, email);
            stmt.setString(5, phone);
            stmt.setString(6, address);
            stmt.setString(7, gender);
            stmt.setString(8, department);

            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Registered Successfully!");
            dispose();
            new LoginForm().setVisible(true);

        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error during registration.");
        }
    }
}
