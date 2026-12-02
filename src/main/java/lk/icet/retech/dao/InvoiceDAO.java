package lk.icet.retech.dao;

import lk.icet.retech.config.DatabaseConfig;
import lk.icet.retech.model.Invoice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public boolean save(Invoice invoice) throws SQLException {
        String sql = "INSERT INTO invoices (invoice_number, repair_job_id, subtotal, discount, " +
                "total_amount, amount_paid, change_amount, payment_method, payment_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, invoice.getInvoiceNumber());
            ps.setInt(2, invoice.getRepairJobId());
            ps.setBigDecimal(3, invoice.getSubtotal());
            ps.setBigDecimal(4, invoice.getDiscount());
            ps.setBigDecimal(5, invoice.getTotalAmount());
            ps.setBigDecimal(6, invoice.getAmountPaid());
            ps.setBigDecimal(7, invoice.getChangeAmount());
            ps.setString(8, invoice.getPaymentMethod());
            ps.setString(9, invoice.getPaymentStatus());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        invoice.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Duplicate invoice number or invalid repair job ID: " + invoice.getInvoiceNumber(), e);
        }
    }

    public List<Invoice> findAll() throws SQLException {
        String sql = "SELECT i.*, r.job_code " +
                "FROM invoices i " +
                "LEFT JOIN repair_jobs r ON i.repair_job_id = r.id " +
                "ORDER BY i.id DESC";
        List<Invoice> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice();
        inv.setId(rs.getInt("id"));
        inv.setInvoiceNumber(rs.getString("invoice_number"));
        inv.setRepairJobId(rs.getInt("repair_job_id"));
        inv.setJobCode(rs.getString("job_code"));
        inv.setSubtotal(rs.getBigDecimal("subtotal"));
        inv.setDiscount(rs.getBigDecimal("discount"));
        inv.setTotalAmount(rs.getBigDecimal("total_amount"));
        inv.setAmountPaid(rs.getBigDecimal("amount_paid"));
        inv.setChangeAmount(rs.getBigDecimal("change_amount"));
        inv.setPaymentMethod(rs.getString("payment_method"));
        inv.setPaymentStatus(rs.getString("payment_status"));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            inv.setCreatedAt(ts.toLocalDateTime());
        }
        return inv;
    }
}