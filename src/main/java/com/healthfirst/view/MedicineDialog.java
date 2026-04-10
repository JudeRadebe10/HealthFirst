package com.healthfirst.view;

import com.healthfirst.dao.SupplierDao;
import com.healthfirst.model.Medicine;
import com.healthfirst.model.Supplier;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MedicineDialog extends JDialog {
    private JTextField nameField;
    private JTextField categoryField;
    private JTextField companyField;
    private JComboBox<Supplier> supplierCombo;
    private JTextField priceField;
    private JTextField quantityField;
    private JTextField reorderField;
    private JTextField expiryField;
    
    private boolean confirmed = false;
    private Medicine medicine;

    public MedicineDialog(Frame parent, Medicine m) {
        super(parent, m == null ? "Add Medicine" : "Edit Medicine", true);
        this.medicine = m == null ? new Medicine() : m;
        initUI();
    }

    private void initUI() {
        setSize(400, 450);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        categoryField = new JTextField(20);
        companyField = new JTextField(20);
        priceField = new JTextField(20);
        quantityField = new JTextField(20);
        reorderField = new JTextField(20);
        expiryField = new JTextField(20);
        expiryField.setToolTipText("Format: YYYY-MM-DD");
        
        supplierCombo = new JComboBox<>();
        List<Supplier> suppliers = new SupplierDao().getAllSuppliers();
        for (Supplier s : suppliers) {
            supplierCombo.addItem(s);
        }

        if (medicine.getId() != 0) {
            nameField.setText(medicine.getName());
            categoryField.setText(medicine.getCategory());
            companyField.setText(medicine.getCompany());
            priceField.setText(String.valueOf(medicine.getPrice()));
            quantityField.setText(String.valueOf(medicine.getQuantity()));
            reorderField.setText(String.valueOf(medicine.getReorderLevel()));
            if (medicine.getExpiryDate() != null) {
                expiryField.setText(medicine.getExpiryDate().toString());
            }
            
            for (int i = 0; i < supplierCombo.getItemCount(); i++) {
                if (supplierCombo.getItemAt(i).getId() == medicine.getSupplierId()) {
                    supplierCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Name:"), gbc); gbc.gridx = 1; formPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Category:"), gbc); gbc.gridx = 1; formPanel.add(categoryField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Company:"), gbc); gbc.gridx = 1; formPanel.add(companyField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("Supplier:"), gbc); gbc.gridx = 1; formPanel.add(supplierCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Price:"), gbc); gbc.gridx = 1; formPanel.add(priceField, gbc);
        gbc.gridx = 0; gbc.gridy = 5; formPanel.add(new JLabel("Stock Qty:"), gbc); gbc.gridx = 1; formPanel.add(quantityField, gbc);
        gbc.gridx = 0; gbc.gridy = 6; formPanel.add(new JLabel("Reorder Level:"), gbc); gbc.gridx = 1; formPanel.add(reorderField, gbc);
        gbc.gridx = 0; gbc.gridy = 7; formPanel.add(new JLabel("Expiry (YYYY-MM-DD):"), gbc); gbc.gridx = 1; formPanel.add(expiryField, gbc);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            try {
                medicine.setName(nameField.getText());
                medicine.setCategory(categoryField.getText());
                medicine.setCompany(companyField.getText());
                Supplier selectedSup = (Supplier) supplierCombo.getSelectedItem();
                if (selectedSup != null) {
                    medicine.setSupplierId(selectedSup.getId());
                }
                medicine.setPrice(Double.parseDouble(priceField.getText()));
                medicine.setQuantity(Integer.parseInt(quantityField.getText()));
                medicine.setReorderLevel(Integer.parseInt(reorderField.getText()));
                medicine.setExpiryDate(java.sql.Date.valueOf(expiryField.getText()));
                confirmed = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please check format of Price, Qty, Reorder Level, and Date(YYYY-MM-DD).", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dispose());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() { return confirmed; }
    public Medicine getMedicine() { return medicine; }
}
