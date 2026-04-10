package com.healthfirst.view;

import com.healthfirst.model.User;
import javax.swing.*;
import java.awt.*;

public class UserDialog extends JDialog {
    private JTextField usernameField;
    private JTextField fullNameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private boolean confirmed = false;
    private User user;
    private String newPassword = null;

    public UserDialog(Frame parent, User u) {
        super(parent, u == null ? "Add User" : "Edit User", true);
        this.user = u == null ? new User() : u;
        initUI();
    }

    private void initUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        fullNameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        roleCombo = new JComboBox<>(new String[]{"CASHIER", "ADMIN"});

        if (user.getId() != 0) {
            usernameField.setText(user.getUsername());
            fullNameField.setText(user.getFullName());
            roleCombo.setSelectedItem(user.getRole());
            passwordField.setToolTipText("Leave blank to keep current password");
        }

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; formPanel.add(fullNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; formPanel.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; formPanel.add(passwordField, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            user.setUsername(usernameField.getText());
            user.setFullName(fullNameField.getText());
            user.setRole(roleCombo.getSelectedItem().toString());
            newPassword = new String(passwordField.getPassword());
            
            if (user.getId() == 0 && newPassword.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password is required for new users.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            confirmed = true;
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() { return confirmed; }
    public User getUser() { return user; }
    public String getNewPassword() { return newPassword; }
}
