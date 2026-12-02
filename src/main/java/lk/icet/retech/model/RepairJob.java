package lk.icet.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RepairJob {
    private String repairId;
    private String customerId;
    private String deviceModel;
    private String issueDescription;
    private LocalDateTime intakeDate;
    private BigDecimal laborCharge;
    private BigDecimal totalAmount;
    private String status;
    private List<RepairPartUsage> usedParts = new ArrayList<>();

    public RepairJob() {}

    public RepairJob(String repairId, String customerId, String deviceModel, String issueDescription,
                     BigDecimal laborCharge, BigDecimal totalAmount, String status, List<RepairPartUsage> usedParts) {
        this.repairId = repairId;
        this.customerId = customerId;
        this.deviceModel = deviceModel;
        this.issueDescription = issueDescription;
        this.laborCharge = laborCharge;
        this.totalAmount = totalAmount;
        this.status = status;
        this.usedParts = usedParts != null ? usedParts : new ArrayList<>();
    }

    public String getRepairId() { return repairId; }
    public void setRepairId(String repairId) { this.repairId = repairId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getDeviceModel() { return deviceModel; }
    public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }

    public LocalDateTime getIntakeDate() { return intakeDate; }
    public void setIntakeDate(LocalDateTime intakeDate) { this.intakeDate = intakeDate; }

    public BigDecimal getLaborCharge() { return laborCharge; }
    public void setLaborCharge(BigDecimal laborCharge) { this.laborCharge = laborCharge; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<RepairPartUsage> getUsedParts() { return usedParts; }
    public void setUsedParts(List<RepairPartUsage> usedParts) { this.usedParts = usedParts; }
}