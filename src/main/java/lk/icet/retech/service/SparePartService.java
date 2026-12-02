package lk.icet.retech.service;

import lk.icet.retech.dao.SparePartDAO;
import lk.icet.retech.model.SparePart;
import lk.icet.retech.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class SparePartService {

    private final SparePartDAO sparePartDAO = new SparePartDAO();

    public boolean addPart(SparePart part) throws SQLException {
        validatePart(part, false);
        return sparePartDAO.save(part);
    }

    public boolean updatePart(SparePart part) throws SQLException {
        validatePart(part, true);
        return sparePartDAO.update(part);
    }

    public boolean restockPart(int partId, int addQty) throws SQLException {
        if (partId <= 0) {
            throw new IllegalArgumentException("Please select a spare part to restock.");
        }
        if (!ValidationUtil.isPositive(addQty)) {
            throw new IllegalArgumentException("Restock quantity must be greater than 0.");
        }
        return sparePartDAO.restock(partId, addQty);
    }

    public boolean deletePart(int partId) throws SQLException {
        if (partId <= 0) {
            throw new IllegalArgumentException("Please select a spare part to delete.");
        }
        return sparePartDAO.delete(partId);
    }

    public List<SparePart> getAllParts() throws SQLException {
        return sparePartDAO.findAll();
    }

    public List<SparePart> searchParts(String keyword, boolean onlyLowStock) throws SQLException {
        return sparePartDAO.search(keyword, onlyLowStock);
    }

    private void validatePart(SparePart part, boolean requireId) {
        if (part == null) {
            throw new IllegalArgumentException("Spare part details are missing.");
        }
        if (requireId && part.getId() <= 0) {
            throw new IllegalArgumentException("Please select a spare part first.");
        }
        if (ValidationUtil.isBlank(part.getPartCode())) {
            throw new IllegalArgumentException("Part code is required.");
        }
        if (ValidationUtil.isBlank(part.getPartName())) {
            throw new IllegalArgumentException("Part name is required.");
        }
        if (!ValidationUtil.isNonNegative(part.getUnitPrice())) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        if (!ValidationUtil.isNonNegative(part.getStockQty())) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (!ValidationUtil.isNonNegative(part.getReorderLevel())) {
            throw new IllegalArgumentException("Reorder level cannot be negative.");
        }
    }
}