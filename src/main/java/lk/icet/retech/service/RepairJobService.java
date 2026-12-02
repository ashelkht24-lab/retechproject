package lk.icet.retech.service;

import lk.icet.retech.dao.RepairJobDAO;
import lk.icet.retech.model.RepairJob;
import lk.icet.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class RepairJobService {
    private final RepairJobDAO repairJobDAO = new RepairJobDAO();

    public boolean createJob(RepairJob job) throws SQLException {
        validateJob(job, false);
        if (ValidationUtil.isBlank(job.getStatus())) {
            job.setStatus("PENDING");
        }
        if (job.getLaborFee() == null) {
            job.setLaborFee(BigDecimal.ZERO);
        }
        return repairJobDAO.save(job);
    }

    public boolean updateJob(RepairJob job) throws SQLException {
        validateJob(job, true);
        if (job.getLaborFee() == null) {
            job.setLaborFee(BigDecimal.ZERO);
        }
        return repairJobDAO.update(job);
    }

    public boolean deleteJob(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Please select a repair job to delete.");
        }
        return repairJobDAO.delete(id);
    }

    public List<RepairJob> getAllJobs() throws SQLException {
        return repairJobDAO.findAll();
    }

    public List<RepairJob> searchJobs(String keyword, String statusFilter) throws SQLException {
        return repairJobDAO.search(keyword, statusFilter);
    }

    private void validateJob(RepairJob job, boolean requireId) {
        if (job == null) {
            throw new IllegalArgumentException("Repair job details are required.");
        }
        if (requireId && job.getId() <= 0) {
            throw new IllegalArgumentException("Please select a repair job from the table first.");
        }
        if (ValidationUtil.isBlank(job.getJobCode())) {
            throw new IllegalArgumentException("Job code is required.");
        }
        if (job.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Please enter a valid Customer ID.");
        }
        if (ValidationUtil.isBlank(job.getDeviceType())) {
            throw new IllegalArgumentException("Device type is required.");
        }
        if (ValidationUtil.isBlank(job.getDeviceModel())) {
            throw new IllegalArgumentException("Device model is required.");
        }
        if (ValidationUtil.isBlank(job.getIssueDescription())) {
            throw new IllegalArgumentException("Issue description is required.");
        }
        if (!ValidationUtil.isNonNegative(job.getLaborFee())) {
            throw new IllegalArgumentException("Labor fee cannot be negative.");
        }
    }
}