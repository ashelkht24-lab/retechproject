package lk.icet.retech.model;

import java.math.BigDecimal;

public class RepairPartUsage {
    private int usageId;
    private String repairId;
    private String partId;
    private String partName;
    private int qtyUsed;
    private BigDecimal unitPriceAtIssue;

    public RepairPartUsage() {}

    public RepairPartUsage(String repairId, String partId, String partName, int qtyUsed, BigDecimal unitPriceAtIssue) {
        this.repairId = repairId;
        this.partId = partId;
        this.partName = partName;
        this.qtyUsed = qtyUsed;
        this.unitPriceAtIssue = unitPriceAtIssue;
    }

    public int getUsageId() { return usageId; }
    public void setUsageId(int usageId) { this.usageId = usageId; }

    public String getRepairId() { return repairId; }
    public void setRepairId(String repairId) { this.repairId = repairId; }

    public String getPartId() { return partId; }
    public void setPartId(String partId) { this.partId = partId; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public int getQtyUsed() { return qtyUsed; }
    public void setQtyUsed(int qtyUsed) { this.qtyUsed = qtyUsed; }

    public BigDecimal getUnitPriceAtIssue() { return unitPriceAtIssue; }
    public void setUnitPriceAtIssue(BigDecimal unitPriceAtIssue) { this.unitPriceAtIssue = unitPriceAtIssue; }

    public BigDecimal getLineTotal() {
        BigDecimal price = unitPriceAtIssue != null ? unitPriceAtIssue : BigDecimal.ZERO;
        return price.multiply(BigDecimal.valueOf(qtyUsed));
    }
}
