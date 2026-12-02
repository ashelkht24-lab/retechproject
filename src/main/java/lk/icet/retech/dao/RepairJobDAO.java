package lk.icet.retech.dao;

import lk.icet.retech.model.RepairJob;
import lk.icet.retech.model.RepairPartUsage;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairJobDAO {

    public boolean insertRepair(Connection conn, RepairJob job) throws SQLException {
        String sql = "INSERT INTO repair (repair_id, customer_id, device_model, issue_description, labor_charge, total_amount, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, job.getRepairId());
            pstm.setString(2, job.getCustomerId());
            pstm.setString(3, job.getDeviceModel());
            pstm.setString(4, job.getIssueDescription());
            pstm.setBigDecimal(5, job.getLaborCharge());
            pstm.setBigDecimal(6, job.getTotalAmount());
            pstm.setString(7, job.getStatus());
            return pstm.executeUpdate() > 0;
        }
    }

    public boolean insertRepairPartUsage(Connection conn, RepairPartUsage usage) throws SQLException {
        String sql = "INSERT INTO repair_part_usage (repair_id, part_id, qty_used, unit_price_at_issue) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, usage.getRepairId());
            pstm.setString(2, usage.getPartId());
            pstm.setInt(3, usage.getQtyUsed());
            pstm.setBigDecimal(4, usage.getUnitPriceAtIssue());
            return pstm.executeUpdate() > 0;
        }
    }

    public boolean deductSparePartStock(Connection conn, String partId, int qtyUsed) throws SQLException {
        String sql = "UPDATE spare_part SET qty_on_hand = qty_on_hand - ? WHERE part_id = ? AND qty_on_hand >= ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, qtyUsed);
            pstm.setString(2, partId);
            pstm.setInt(3, qtyUsed);
            return pstm.executeUpdate() > 0;
        }
    }

    public boolean restoreSparePartStock(Connection conn, String partId, int qtyToRestore) throws SQLException {
        String sql = "UPDATE spare_part SET qty_on_hand = qty_on_hand + ? WHERE part_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, qtyToRestore);
            pstm.setString(2, partId);
            return pstm.executeUpdate() > 0;
        }
    }

    public boolean updateRepairStatus(Connection conn, String repairId, String newStatus) throws SQLException {
        String sql = "UPDATE repair SET status = ? WHERE repair_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, newStatus);
            pstm.setString(2, repairId);
            return pstm.executeUpdate() > 0;
        }
    }

    public BigDecimal getCurrentPartPrice(Connection conn, String partId) throws SQLException {
        String sql = "SELECT unit_price FROM spare_part WHERE part_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, partId);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("unit_price");
                }
            }
        }
        return null;
    }

    public List<RepairPartUsage> getPartUsagesByRepairId(Connection conn, String repairId) throws SQLException {
        String sql = "SELECT usage_id, repair_id, part_id, qty_used, unit_price_at_issue FROM repair_part_usage WHERE repair_id = ?";
        List<RepairPartUsage> usages = new ArrayList<>();
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, repairId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    RepairPartUsage usage = new RepairPartUsage();
                    usage.setUsageId(rs.getInt("usage_id"));
                    usage.setRepairId(rs.getString("repair_id"));
                    usage.setPartId(rs.getString("part_id"));
                    usage.setQtyUsed(rs.getInt("qty_used"));
                    usage.setUnitPriceAtIssue(rs.getBigDecimal("unit_price_at_issue"));
                    usages.add(usage);
                }
            }
        }
        return usages;
    }

    public String getRepairStatus(Connection conn, String repairId) throws SQLException {
        String sql = "SELECT status FROM repair WHERE repair_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, repairId);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        }
        return null;
    }

    public List<RepairJob> getAllRepairJobs(Connection conn) throws SQLException {
        String sql = "SELECT * FROM repair ORDER BY intake_date DESC";
        List<RepairJob> jobs = new ArrayList<>();
        try (PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                RepairJob job = new RepairJob();
                job.setRepairId(rs.getString("repair_id"));
                job.setCustomerId(rs.getString("customer_id"));
                job.setDeviceModel(rs.getString("device_model"));
                job.setIssueDescription(rs.getString("issue_description"));
                Timestamp ts = rs.getTimestamp("intake_date");
                if (ts != null) {
                    job.setIntakeDate(ts.toLocalDateTime());
                }
                job.setLaborCharge(rs.getBigDecimal("labor_charge"));
                job.setTotalAmount(rs.getBigDecimal("total_amount"));
                job.setStatus(rs.getString("status"));
                jobs.add(job);
            }
        }S
        return jobs;
    }
}