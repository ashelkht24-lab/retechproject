package lk.icet.retech.dao;

import lk.icet.retech.config.DatabaseConfig;
import lk.icet.retech.model.RepairJob;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepairJobDAO {

    public boolean save(RepairJob job) throws SQLException {
        String sql = "INSERT INTO repair_jobs (job_code, customer_id, device_type, device_model, " +
                "serial_number, issue_description, assigned_technician, diagnosis_notes, " +
                "estimated_completion_date, status, labor_fee) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, job.getJobCode());
            ps.setInt(2, job.getCustomerId());
            ps.setString(3, job.getDeviceType());
            ps.setString(4, job.getDeviceModel());
            ps.setString(5, job.getSerialNumber());
            ps.setString(6, job.getIssueDescription());
            ps.setString(7, job.getAssignedTechnician());
            ps.setString(8, job.getDiagnosisNotes());
            if (job.getEstimatedCompletionDate() != null) {
                ps.setDate(9, Date.valueOf(job.getEstimatedCompletionDate()));
            } else {
                ps.setNull(9, Types.DATE);
            }
            ps.setString(10, job.getStatus());
            ps.setBigDecimal(11, job.getLaborFee());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        job.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Duplicate job code or invalid customer ID: " + job.getJobCode(), e);
        }
    }

    public boolean update(RepairJob job) throws SQLException {
        String sql = "UPDATE repair_jobs SET job_code = ?, customer_id = ?, device_type = ?, " +
                "device_model = ?, serial_number = ?, issue_description = ?, assigned_technician = ?, " +
                "diagnosis_notes = ?, estimated_completion_date = ?, status = ?, labor_fee = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, job.getJobCode());
            ps.setInt(2, job.getCustomerId());
            ps.setString(3, job.getDeviceType());
            ps.setString(4, job.getDeviceModel());
            ps.setString(5, job.getSerialNumber());
            ps.setString(6, job.getIssueDescription());
            ps.setString(7, job.getAssignedTechnician());
            ps.setString(8, job.getDiagnosisNotes());
            if (job.getEstimatedCompletionDate() != null) {
                ps.setDate(9, Date.valueOf(job.getEstimatedCompletionDate()));
            } else {
                ps.setNull(9, Types.DATE);
            }
            ps.setString(10, job.getStatus());
            ps.setBigDecimal(11, job.getLaborFee());
            ps.setInt(12, job.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Duplicate job code or invalid reference: " + job.getJobCode(), e);
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM repair_jobs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Cannot delete repair job because billing/invoice records exist.", e);
        }
    }

    public List<RepairJob> findAll() throws SQLException {
        String sql = "SELECT r.*, c.full_name AS customer_name " +
                "FROM repair_jobs r " +
                "LEFT JOIN customers c ON r.customer_id = c.id " +
                "ORDER BY r.id DESC";
        List<RepairJob> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<RepairJob> search(String keyword, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, c.full_name AS customer_name " +
                        "FROM repair_jobs r " +
                        "LEFT JOIN customers c ON r.customer_id = c.id " +
                        "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(r.job_code) LIKE ? OR LOWER(r.device_model) LIKE ? " +
                    "OR LOWER(r.assigned_technician) LIKE ? OR LOWER(c.full_name) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            sql.append("AND r.status = ? ");
            params.add(statusFilter.trim());
        }

        sql.append("ORDER BY r.id DESC");

        List<RepairJob> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private RepairJob mapRow(ResultSet rs) throws SQLException {
        RepairJob job = new RepairJob();
        job.setId(rs.getInt("id"));
        job.setJobCode(rs.getString("job_code"));
        job.setCustomerId(rs.getInt("customer_id"));
        job.setCustomerName(rs.getString("customer_name"));
        job.setDeviceType(rs.getString("device_type"));
        job.setDeviceModel(rs.getString("device_model"));
        job.setSerialNumber(rs.getString("serial_number"));
        job.setIssueDescription(rs.getString("issue_description"));
        job.setAssignedTechnician(rs.getString("assigned_technician"));
        job.setDiagnosisNotes(rs.getString("diagnosis_notes"));

        Date estDate = rs.getDate("estimated_completion_date");
        if (estDate != null) {
            job.setEstimatedCompletionDate(estDate.toLocalDate());
        }

        job.setStatus(rs.getString("status"));
        job.setLaborFee(rs.getBigDecimal("labor_fee"));
        return job;
    }
}