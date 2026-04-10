package com.healthfirst.view;

import com.healthfirst.model.Supplier;
import javax.swing.*;
import java.awt.*;

public class SupplierDialog extends JDialog {
    private JTextField nameField;
    private JTextField contactField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextArea addressField;
    private boolean confirmed = false;
    private Supplier supplier;

    // Call with null for a new supplier, or pass a Supplier to edit
    public SupplierDialog(Frame parent, Supplier s) {
        super(parent, s == null ? "Add Supplier" : "Edit Supplier", true);
        this.supplier = s == null ? new Supplier() : s;
        initUI();
    }

    private void initUI() {
        setSize(400, 350);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        nameField = new JTextField(20);
        contactField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);
        addressField = new JTextArea(3, 20);
        
        if (supplier.getId() != 0) {
            nameField.setText(supplier.getName());
            contactField.setText(supplier.getContactPerson());
            phoneField.setText(supplier.getPhone());
            emailField.setText(supplier.getEmail());
            addressField.setText(supplier.getAddress());
        }

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Contact Person:"), gbc);
        gbc.gridx = 1; formPanel.add(contactField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; formPanel.add(phoneField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; formPanel.add(new JScrollPane(addressField), gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            supplier.setName(nameField.getText());
            supplier.setContactPerson(contactField.getText());
            supplier.setPhone(phoneField.getText());
            supplier.setEmail(emailField.getText());
            supplier.setAddress(addressField.getText());
            confirmed = true;
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() { return confirmed; }
    public Supplier getSupplier() { return supplier; }
}
