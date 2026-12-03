package lk.icet.retech.service;

import lk.icet.retech.config.DatabaseConfig;
import lk.icet.retech.dao.RepairJobDAO;
import lk.icet.retech.model.RepairJob;
import lk.icet.retech.model.RepairPartUsage;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class RepairJobService {

    private final RepairJobDAO repairJobDAO = new RepairJobDAO();

    public boolean processRepairIntake(RepairJob job) throws Exception {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            BigDecimal partsTotal = BigDecimal.ZERO;
            for (RepairPartUsage usage : job.getUsedParts()) {
                BigDecimal currentUnitPrice = repairJobDAO.getCurrentPartPrice(conn, usage.getPartId());
                if (currentUnitPrice == null) {
                    throw new Exception("Spare part not found: " + usage.getPartId());
                }
                usage.setRepairId(job.getRepairId());
                usage.setUnitPriceAtIssue(currentUnitPrice);
                partsTotal = partsTotal.add(usage.getLineTotal());
            }

            BigDecimal labor = job.getLaborCharge() != null ? job.getLaborCharge() : BigDecimal.ZERO;
            job.setTotalAmount(labor.add(partsTotal));
            if (job.getStatus() == null || job.getStatus().isBlank()) {
                job.setStatus("PENDING");
            }

            if (!repairJobDAO.insertRepair(conn, job)) {
                throw new Exception("Failed to insert repair record.");
            }

            for (RepairPartUsage usage : job.getUsedParts()) {
                if (!repairJobDAO.insertRepairPartUsage(conn, usage)) {
                    throw new Exception("Failed to record part usage for: " + usage.getPartId());
                }
                if (!repairJobDAO.deductSparePartStock(conn, usage.getPartId(), usage.getQtyUsed())) {
                    throw new Exception("Insufficient stock for part: " + usage.getPartId());
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public boolean cancelRepairAndRestoreStock(String repairId) throws Exception {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            String currentStatus = repairJobDAO.getRepairStatus(conn, repairId);
            if (currentStatus == null) {
                throw new Exception("Repair not found: " + repairId);
            }
            if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
                throw new Exception("Repair is already cancelled.");
            }
            if ("COMPLETED".equalsIgnoreCase(currentStatus)) {
                throw new Exception("Completed repair cannot be cancelled.");
            }

            if (!repairJobDAO.updateRepairStatus(conn, repairId, "CANCELLED")) {
                throw new Exception("Failed to update repair status to CANCELLED.");
            }

            List<RepairPartUsage> usedParts = repairJobDAO.getPartUsagesByRepairId(conn, repairId);
            for (RepairPartUsage usage : usedParts) {
                if (!repairJobDAO.restoreSparePartStock(conn, usage.getPartId(), usage.getQtyUsed())) {
                    throw new Exception("Failed to restore stock for part: " + usage.getPartId());
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public List<RepairJob> getAllRepairJobs() throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection()) {
            return repairJobDAO.getAllRepairJobs(conn);
        }
    }
}