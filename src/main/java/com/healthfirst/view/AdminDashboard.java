package com.healthfirst.view;

import com.healthfirst.dao.*;
import com.healthfirst.model.*;
import com.healthfirst.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AdminDashboard extends JFrame {

    private MedicineDao medicineDao = new MedicineDao();
    private SupplierDao supplierDao = new SupplierDao();
    private UserDao userDao = new UserDao();
    private ReportDao reportDao = new ReportDao();

    public AdminDashboard() {
        setTitle("HealthFirst - Admin Dashboard");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("HealthFirst Administrator");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        
        JLabel userLabel = new JLabel("Logged in as: " + SessionManager.getCurrentUser().getFullName());
        userLabel.setForeground(Color.WHITE);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(this::handleLogout);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightHeader.setOpaque(false);
        rightHeader.add(userLabel);
        rightHeader.add(logoutBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // Sidebar / Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        tabbedPane.addTab("Medicines", createMedicinesPanel());
        tabbedPane.addTab("Suppliers", createSuppliersPanel());
        tabbedPane.addTab("Users", createUsersPanel());
        tabbedPane.addTab("Reports", createReportsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void handleLogout(ActionEvent e) {
        SessionManager.clearSession();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private JPanel createMedicinesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Category", "Company", "Price", "Qty", "Reorder Level", "Expiry"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            for(Medicine m : medicineDao.getAllMedicines()) {
                model.addRow(new Object[]{m.getId(), m.getName(), m.getCategory(), m.getCompany(), m.getPrice(), m.getQuantity(), m.getReorderLevel(), m.getExpiryDate()});
            }
        };
        loadData.run();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        
        addBtn.addActionListener(e -> {
            MedicineDialog dialog = new MedicineDialog(this, null);
            dialog.setVisible(true);
            if(dialog.isConfirmed() && medicineDao.addMedicine(dialog.getMedicine())) {
                loadData.run();
            }
        });
        
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                Medicine med = medicineDao.getAllMedicines().stream().filter(m -> m.getId() == id).findFirst().orElse(null);
                if(med != null) {
                    MedicineDialog dialog = new MedicineDialog(this, med);
                    dialog.setVisible(true);
                    if(dialog.isConfirmed() && medicineDao.updateMedicine(dialog.getMedicine())) {
                        loadData.run();
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a medicine to edit");
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                if(JOptionPane.showConfirmDialog(this, "Delete selected medicine?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    medicineDao.deleteMedicine(id);
                    loadData.run();
                }
            }
        });

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(deleteBtn);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSuppliersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Contact Person", "Phone", "Email", "Address"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            for(Supplier s : supplierDao.getAllSuppliers()) {
                model.addRow(new Object[]{s.getId(), s.getName(), s.getContactPerson(), s.getPhone(), s.getEmail(), s.getAddress()});
            }
        };
        loadData.run();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        
        addBtn.addActionListener(e -> {
            SupplierDialog dialog = new SupplierDialog(this, null);
            dialog.setVisible(true);
            if(dialog.isConfirmed() && supplierDao.addSupplier(dialog.getSupplier())) loadData.run();
        });
        
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                Supplier sup = supplierDao.getAllSuppliers().stream().filter(s -> s.getId() == id).findFirst().orElse(null);
                if(sup != null) {
                    SupplierDialog dialog = new SupplierDialog(this, sup);
                    dialog.setVisible(true);
                    if(dialog.isConfirmed() && supplierDao.updateSupplier(dialog.getSupplier())) loadData.run();
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                if(JOptionPane.showConfirmDialog(this, "Delete selected supplier?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    supplierDao.deleteSupplier(id);
                    loadData.run();
                }
            }
        });

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(deleteBtn);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Username", "Role", "Full Name"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        
        Runnable loadData = () -> {
            model.setRowCount(0);
            for(User u : userDao.getAllUsers()) {
                model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole(), u.getFullName()});
            }
        };
        loadData.run();

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        
        addBtn.addActionListener(e -> {
            UserDialog dialog = new UserDialog(this, null);
            dialog.setVisible(true);
            if(dialog.isConfirmed() && userDao.addUser(dialog.getUser(), dialog.getNewPassword())) loadData.run();
        });
        
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                User u = userDao.getAllUsers().stream().filter(usr -> usr.getId() == id).findFirst().orElse(null);
                if(u != null) {
                    UserDialog dialog = new UserDialog(this, u);
                    dialog.setVisible(true);
                    if(dialog.isConfirmed() && userDao.updateUser(dialog.getUser(), dialog.getNewPassword())) loadData.run();
                }
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                if(id == SessionManager.getCurrentUser().getId()) {
                    JOptionPane.showMessageDialog(this, "You cannot delete yourself.");
                    return;
                }
                if(JOptionPane.showConfirmDialog(this, "Delete selected user?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    userDao.deleteUser(id);
                    loadData.run();
                }
            }
        });

        toolbar.add(addBtn); toolbar.add(editBtn); toolbar.add(deleteBtn);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JComponent createReportsPanel() {
        JTabbedPane reportTabs = new JTabbedPane();
        
        // Sales Report Tab
        JPanel salesPanel = new JPanel(new BorderLayout());
        DefaultTableModel salesModel = new DefaultTableModel(new String[]{"Date", "Total Amount", "Cashier Name"}, 0);
        JTable salesTable = new JTable(salesModel);
        JPanel salesToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField startField = new JTextField(10); startField.setToolTipText("YYYY-MM-DD");
        JTextField endField = new JTextField(10); endField.setToolTipText("YYYY-MM-DD");
        JButton loadSalesBtn = new JButton("Load Sales");
        salesToolbar.add(new JLabel("Start:")); salesToolbar.add(startField);
        salesToolbar.add(new JLabel("End:")); salesToolbar.add(endField);
        salesToolbar.add(loadSalesBtn);
        loadSalesBtn.addActionListener(e -> {
            salesModel.setRowCount(0);
            for(Object[] row : reportDao.getSalesReport(startField.getText(), endField.getText())) {
                salesModel.addRow(row);
            }
        });
        salesPanel.add(salesToolbar, BorderLayout.NORTH);
        salesPanel.add(new JScrollPane(salesTable), BorderLayout.CENTER);
        
        // Inventory Tab
        JPanel invPanel = new JPanel(new BorderLayout());
        DefaultTableModel invModel = new DefaultTableModel(new String[]{"Medicine Name", "Qty", "Reorder Level", "Supplier"}, 0);
        JTable invTable = new JTable(invModel);
        JButton loadInvBtn = new JButton("Load Low Stock Alerts");
        loadInvBtn.addActionListener(e -> {
            invModel.setRowCount(0);
            for(Object[] row : reportDao.getLowStockReport()) invModel.addRow(row);
        });
        invPanel.add(loadInvBtn, BorderLayout.NORTH);
        invPanel.add(new JScrollPane(invTable), BorderLayout.CENTER);
        
        // Expiry Tab
        JPanel expPanel = new JPanel(new BorderLayout());
        DefaultTableModel expModel = new DefaultTableModel(new String[]{"Medicine Name", "Expiry Date", "Qty", "Supplier"}, 0);
        JTable expTable = new JTable(expModel);
        JButton loadExpBtn = new JButton("Load Expiry Alerts (<30 Days)");
        loadExpBtn.addActionListener(e -> {
            expModel.setRowCount(0);
            for(Object[] row : reportDao.getExpiryReport()) expModel.addRow(row);
        });
        expPanel.add(loadExpBtn, BorderLayout.NORTH);
        expPanel.add(new JScrollPane(expTable), BorderLayout.CENTER);
        
        reportTabs.addTab("Sales", salesPanel);
        reportTabs.addTab("Inventory Alerts", invPanel);
        reportTabs.addTab("Expiry Alerts", expPanel);
        
        return reportTabs;
    }
}
