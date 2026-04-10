package com.healthfirst.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {
    
    // Returns List of Object[]: {Date, Total Amount, Cashier Name}
    public List<Object[]> getSalesReport(String startDate, String endDate) {
        List<Object[]> report = new ArrayList<>();
        String sql = "SELECT s.sale_date, s.total_amount, u.full_name " +
                     "FROM sales s JOIN users u ON s.user_id = u.id " +
                     "WHERE DATE(s.sale_date) BETWEEN ? AND ? " +
                     "ORDER BY s.sale_date DESC";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             stmt.setString(1, startDate);
             stmt.setString(2, endDate);
             ResultSet rs = stmt.executeQuery();
             
             while (rs.next()) {
                 Object[] row = new Object[3];
                 row[0] = rs.getTimestamp("sale_date");
                 row[1] = rs.getDouble("total_amount");
                 row[2] = rs.getString("full_name");
                 report.add(row);
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return report;
    }

    // Returns List of Object[]: {Medicine Name, Current Stock, Reorder Level, Supplier Name}
    public List<Object[]> getLowStockReport() {
        List<Object[]> report = new ArrayList<>();
        String sql = "SELECT m.name as medicine_name, m.quantity, m.reorder_level, s.name as supplier_name " +
                     "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.id " +
                     "WHERE m.quantity <= m.reorder_level";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
             while (rs.next()) {
                 Object[] row = new Object[4];
                 row[0] = rs.getString("medicine_name");
                 row[1] = rs.getInt("quantity");
                 row[2] = rs.getInt("reorder_level");
                 row[3] = rs.getString("supplier_name");
                 report.add(row);
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return report;
    }

    // Returns List of Object[]: {Medicine Name, Expiry Date, Current Stock, Supplier Name}
    public List<Object[]> getExpiryReport() {
        List<Object[]> report = new ArrayList<>();
        // Items expiring within 30 days
        String sql = "SELECT m.name as medicine_name, m.expiry_date, m.quantity, s.name as supplier_name " +
                     "FROM medicines m LEFT JOIN suppliers s ON m.supplier_id = s.id " +
                     "WHERE m.expiry_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                     "ORDER BY m.expiry_date ASC";
                     
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
             while (rs.next()) {
                 Object[] row = new Object[4];
                 row[0] = rs.getString("medicine_name");
                 row[1] = rs.getDate("expiry_date");
                 row[2] = rs.getInt("quantity");
                 row[3] = rs.getString("supplier_name");
                 report.add(row);
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return report;
    }
}
