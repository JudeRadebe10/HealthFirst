package com.healthfirst.dao;

import com.healthfirst.model.Medicine;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDao {
    
    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
             while (rs.next()) {
                 list.add(extractMedicine(rs));
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public List<Medicine> searchMedicines(String keyword) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE name LIKE ? OR category LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             String token = "%" + keyword + "%";
             stmt.setString(1, token);
             stmt.setString(2, token);
             
             ResultSet rs = stmt.executeQuery();
             while (rs.next()) {
                 list.add(extractMedicine(rs));
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addMedicine(Medicine m) {
        String sql = "INSERT INTO medicines (name, category, company, supplier_id, price, quantity, reorder_level, expiry_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             stmt.setString(1, m.getName());
             stmt.setString(2, m.getCategory());
             stmt.setString(3, m.getCompany());
             stmt.setInt(4, m.getSupplierId());
             stmt.setDouble(5, m.getPrice());
             stmt.setInt(6, m.getQuantity());
             stmt.setInt(7, m.getReorderLevel());
             stmt.setDate(8, m.getExpiryDate());
             
             return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateMedicine(Medicine m) {
        String sql = "UPDATE medicines SET name = ?, category = ?, company = ?, supplier_id = ?, price = ?, quantity = ?, reorder_level = ?, expiry_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
             stmt.setString(1, m.getName());
             stmt.setString(2, m.getCategory());
             stmt.setString(3, m.getCompany());
             stmt.setInt(4, m.getSupplierId());
             stmt.setDouble(5, m.getPrice());
             stmt.setInt(6, m.getQuantity());
             stmt.setInt(7, m.getReorderLevel());
             stmt.setDate(8, m.getExpiryDate());
             stmt.setInt(9, m.getId());
             
             return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMedicine(int id) {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Medicine extractMedicine(ResultSet rs) throws SQLException {
         Medicine m = new Medicine();
         m.setId(rs.getInt("id"));
         m.setName(rs.getString("name"));
         m.setCategory(rs.getString("category"));
         m.setCompany(rs.getString("company"));
         m.setSupplierId(rs.getInt("supplier_id"));
         m.setPrice(rs.getDouble("price"));
         m.setQuantity(rs.getInt("quantity"));
         m.setReorderLevel(rs.getInt("reorder_level"));
         m.setExpiryDate(rs.getDate("expiry_date"));
         return m;
    }
}
