package lk.icet.retech.model;

import java.math.BigDecimal;

    public class SparePart {
    private int id;
    private String partCode;
    private String partName;
    private String category;
    private String compatibleDevice;
    private BigDecimal unitPrice;
    private int stockQty;
    private int reorderLevel;

    public SparePart() {}

    public SparePart(int id, String partCode, String partName, String category, String compatibleDevice,
                     BigDecimal unitPrice, int stockQty, int reorderLevel) {
        this.id = id;
        this.partCode = partCode;
        this.partName = partName;
        this.category = category;
        this.compatibleDevice = compatibleDevice;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public SparePart(String partCode, String partName, String category, String compatibleDevice,
                     BigDecimal unitPrice, int stockQty, int reorderLevel) {
        this.partCode = partCode;
        this.partName = partName;
        this.category = category;
        this.compatibleDevice = compatibleDevice;
        this.unitPrice = unitPrice;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel;
    }

    public boolean isLowStock() {
        return stockQty <= reorderLevel;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPartCode() { return partCode; }
    public void setPartCode(String partCode) { this.partCode = partCode; }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCompatibleDevice() { return compatibleDevice; }
    public void setCompatibleDevice(String compatibleDevice) { this.compatibleDevice = compatibleDevice; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public int getStockQty() { return stockQty; }
    public void setStockQty(int stockQty) { this.stockQty = stockQty; }

    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    @Override
    public String toString() {
        return partCode + " - " + partName;
    }
}