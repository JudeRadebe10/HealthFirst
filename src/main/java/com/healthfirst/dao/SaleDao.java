package com.healthfirst.dao;

import com.healthfirst.model.CartItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SaleDao {
    
    public boolean processCheckout(int cashierId, List<CartItem> cart) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Insert Sale record
            double totalAmount = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
            String sqlSale = "INSERT INTO sales (user_id, total_amount) VALUES (?, ?)";
            
            int saleId = -1;
            try (PreparedStatement stmtSale = conn.prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS)) {
                stmtSale.setInt(1, cashierId);
                stmtSale.setDouble(2, totalAmount);
                stmtSale.executeUpdate();
                
                try (ResultSet rs = stmtSale.getGeneratedKeys()) {
                    if (rs.next()) {
                        saleId = rs.getInt(1);
                    }
                }
            }
            
            if (saleId == -1) throw new SQLException("Failed to create sale record.");

            // 2. Iterate Cart Items and update
            String sqlItem = "INSERT INTO sale_items (sale_id, medicine_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlUpdateStock = "UPDATE medicines SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
            
            try (PreparedStatement stmtItem = conn.prepareStatement(sqlItem);
                 PreparedStatement stmtStock = conn.prepareStatement(sqlUpdateStock)) {
                 
                for (CartItem item : cart) {
                    // Update inventory
                    stmtStock.setInt(1, item.getQuantity());
                    stmtStock.setInt(2, item.getMedicine().getId());
                    stmtStock.setInt(3, item.getQuantity()); 
                    int updated = stmtStock.executeUpdate();
                    if (updated == 0) throw new SQLException("Insufficient stock for: " + item.getMedicine().getName());
                    
                    // Insert item records
                    stmtItem.setInt(1, saleId);
                    stmtItem.setInt(2, item.getMedicine().getId());
                    stmtItem.setInt(3, item.getQuantity());
                    stmtItem.setDouble(4, item.getMedicine().getPrice());
                    stmtItem.setDouble(5, item.getSubtotal());
                    stmtItem.executeUpdate();
                }
            }

            conn.commit(); // Save and Commit
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            throw e; // Bubble up the error message for the UI
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }
}
