package lk.icet.retech.dao;

import lk.icet.retech.config.DatabaseConfig;
import lk.icet.retech.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public boolean save(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (full_name, phone, email, address) VALUES (?, ?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getFullName().trim());
            ps.setString(2, customer.getPhone().trim());
            ps.setString(3, customer.getEmail() == null ? null : customer.getEmail().trim());
            ps.setString(4, customer.getAddress() == null ? null : customer.getAddress().trim());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        customer.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Customer customer) throws SQLException {
        String sql = "UPDATE customers SET full_name = ?, phone = ?, email = ?, address = ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName().trim());
            ps.setString(2, customer.getPhone().trim());
            ps.setString(3, customer.getEmail() == null ? null : customer.getEmail().trim());
            ps.setString(4, customer.getAddress() == null ? null : customer.getAddress().trim());
            ps.setInt(5, customer.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasRepairHistory(int customerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM repairs WHERE customer_id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean delete(int customerId) throws SQLException {
        if (hasRepairHistory(customerId)) {
            throw new SQLException("Cannot delete customer because repair records are linked to this customer.");
        }
        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT id, full_name, phone, email, address, created_at FROM customers ORDER BY id DESC";
        List<Customer> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Customer> search(String keyword) throws SQLException {
        String sql = "SELECT id, full_name, phone, email, address, created_at FROM customers " +
                "WHERE CAST(id AS CHAR) LIKE ? OR LOWER(full_name) LIKE ? OR phone LIKE ? ORDER BY id DESC";
        List<Customer> list = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            ps.setString(2, pattern);
            ps.setString(3, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getTimestamp("created_at")
        );
    }
}