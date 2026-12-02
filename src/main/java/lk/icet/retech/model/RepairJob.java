package lk.icet.retech.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RepairJob {
    private int id;
    private String jobCode;
    private int customerId;
    private String customerName;
    private String deviceType;
    private String deviceModel;
    private String serialNumber;
    private String issueDescription;
    private String assignedTechnician;
    private String diagnosisNotes;
    private LocalDate estimatedCompletionDate;
    private String status; // PENDING, IN_PROGRESS, COMPLETED, DELIVERED, CANCELLED
    private BigDecimal laborFee;

    public RepairJob() {
    }

    public RepairJob(String jobCode, int customerId, String deviceType, String deviceModel,
                     String serialNumber, String issueDescription, String assignedTechnician,
                     String diagnosisNotes, LocalDate estimatedCompletionDate,
                     String status, BigDecimal laborFee) {
        this.jobCode = jobCode;
        this.customerId = customerId;
        this.deviceType = deviceType;
        this.deviceModel = deviceModel;
        this.serialNumber = serialNumber;
        this.issueDescription = issueDescription;
        this.assignedTechnician = assignedTechnician;
        this.diagnosisNotes = diagnosisNotes;
        this.estimatedCompletionDate = estimatedCompletionDate;
        this.status = status;
        this.laborFee = laborFee;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJobCode() {
        return jobCode;
    }

    public void setJobCode(String jobCode) {
        this.jobCode = jobCode;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public String getAssignedTechnician() {
        return assignedTechnician;
    }

    public void setAssignedTechnician(String assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }

    public String getDiagnosisNotes() {
        return diagnosisNotes;
    }

    public void setDiagnosisNotes(String diagnosisNotes) {
        this.diagnosisNotes = diagnosisNotes;
    }

    public LocalDate getEstimatedCompletionDate() {
        return estimatedCompletionDate;
    }

    public void setEstimatedCompletionDate(LocalDate estimatedCompletionDate) {
        this.estimatedCompletionDate = estimatedCompletionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getLaborFee() {
        return laborFee;
    }

    public void setLaborFee(BigDecimal laborFee) {
        this.laborFee = laborFee;
    }
}
