package com.healthfirst.view;

import com.healthfirst.dao.MedicineDao;
import com.healthfirst.dao.SaleDao;
import com.healthfirst.model.CartItem;
import com.healthfirst.model.Medicine;
import com.healthfirst.util.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CashierDashboard extends JFrame {
    
    private MedicineDao medicineDao;
    private SaleDao saleDao;
    
    private JTable searchTable;
    private DefaultTableModel searchTableModel;
    
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    
    private List<CartItem> cart;
    private JLabel totalLabel;

    public CashierDashboard() {
        medicineDao = new MedicineDao();
        saleDao = new SaleDao();
        cart = new ArrayList<>();
        
        setTitle("HealthFirst - POS (Cashier)");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(39, 174, 96));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("HealthFirst Point of Sale");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        
        JLabel userLabel = new JLabel("Cashier: " + SessionManager.getCurrentUser().getFullName());
        userLabel.setForeground(Color.WHITE);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            SessionManager.clearSession();
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightHeader.setOpaque(false);
        rightHeader.add(userLabel);
        rightHeader.add(logoutBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createSearchPanel(), createCartPanel());
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Search Medicines"));
        
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        top.add(new JLabel("Keyword:"));
        top.add(searchField);
        top.add(searchBtn);
        
        searchBtn.addActionListener(e -> loadMedicines(searchField.getText()));

        searchTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Stock", "Price"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        searchTable = new JTable(searchTableModel);
        
        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.addActionListener(this::handleAddToCart);
        
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(searchTable), BorderLayout.CENTER);
        panel.add(addToCartBtn, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Current Sale Cart"));

        cartTableModel = new DefaultTableModel(new String[]{"Medicine", "Qty", "Unit Price", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        cartTable = new JTable(cartTableModel);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Total: $0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton clearBtn = new JButton("Clear Cart");
        JButton checkoutBtn = new JButton("Process Checkout");
        checkoutBtn.setBackground(new Color(46, 204, 113));
        checkoutBtn.setForeground(Color.WHITE);
        
        clearBtn.addActionListener(e -> {
            cart.clear();
            refreshCart();
        });
        checkoutBtn.addActionListener(this::handleCheckout);
        
        actionPanel.add(clearBtn);
        actionPanel.add(checkoutBtn);
        
        bottomPanel.add(totalLabel, BorderLayout.CENTER);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadMedicines(String keyword) {
        searchTableModel.setRowCount(0);
        List<Medicine> medicines = medicineDao.searchMedicines(keyword);
        for (Medicine m : medicines) {
            searchTableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getQuantity(), m.getPrice()
            });
        }
    }

    private void handleAddToCart(ActionEvent e) {
        int selectedRow = searchTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a medicine.");
            return;
        }

        int medId = (int) searchTableModel.getValueAt(selectedRow, 0);
        int availableStock = (int) searchTableModel.getValueAt(selectedRow, 2);
        
        if (availableStock <= 0) {
            JOptionPane.showMessageDialog(this, "Out of stock.");
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (input != null && !input.trim().isEmpty()) {
            try {
                int qty = Integer.parseInt(input);
                if (qty <= 0) return;
                if (qty > availableStock) {
                    JOptionPane.showMessageDialog(this, "Not enough stock.");
                    return;
                }
                
                Medicine medicine = medicineDao.searchMedicines(searchTableModel.getValueAt(selectedRow, 1).toString()).get(0);
                cart.add(new CartItem(medicine, qty));
                refreshCart();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity.");
            }
        }
    }

    private void refreshCart() {
        cartTableModel.setRowCount(0);
        double total = 0;
        for (CartItem item : cart) {
            cartTableModel.addRow(new Object[]{
                item.getMedicine().getName(),
                item.getQuantity(),
                item.getMedicine().getPrice(),
                item.getSubtotal()
            });
            total += item.getSubtotal();
        }
        totalLabel.setText(String.format("Total: $%.2f", total));
    }

    private void handleCheckout(ActionEvent e) {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Process sale?", "Checkout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = saleDao.processCheckout(SessionManager.getCurrentUser().getId(), cart);
                if (success) {
                    com.healthfirst.util.BillGeneratorUtil.generateAndShowReceipt(this, SessionManager.getCurrentUser().getFullName(), new ArrayList<>(cart));
                    cart.clear();
                    refreshCart();
                    loadMedicines("");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
