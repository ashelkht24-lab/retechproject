package lk.icet.retech.dao;

import lk.icet.retech.config.DatabaseConfig;
import lk.icet.retech.model.SparePart;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SparePartDAO {

    public boolean existsByPartCode(String partCode, Integer excludeId) throws SQLException {
        String sql = excludeId == null
                ? "SELECT COUNT(*) FROM spare_parts WHERE UPPER(part_code) = UPPER(?)"
                : "SELECT COUNT(*) FROM spare_parts WHERE UPPER(part_code) = UPPER(?) AND id <> ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, partCode.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean save(SparePart part) throws SQLException {
        if (existsByPartCode(part.getPartCode(), null)) {
            throw new SQLException("Duplicate part code: " + part.getPartCode());
        }
        String sql = "INSERT INTO spare_parts (part_code, part_name, category, compatible_device, unit_price, stock_qty, reorder_level) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, part.getPartCode().trim().toUpperCase());
            ps.setString(2, part.getPartName().trim());
            ps.setString(3, part.getCategory() == null ? null : part.getCategory().trim());
            ps.setString(4, part.getCompatibleDevice() == null ? null : part.getCompatibleDevice().trim());
            ps.setBigDecimal(5, part.getUnitPrice());
            ps.setInt(6, part.getStockQty());
            ps.setInt(7, part.getReorderLevel());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        part.setId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(SparePart part) throws SQLException {
        if (existsByPartCode(part.getPartCode(), part.getId())) {
            throw new SQLException("Duplicate part code: " + part.getPartCode());
        }
        String sql = "UPDATE spare_parts SET part_code = ?, part_name = ?, category = ?, compatible_device = ?, " +
                "unit_price = ?, stock_qty = ?, reorder_level = ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, part.getPartCode().trim().toUpperCase());
            ps.setString(2, part.getPartName().trim());
            ps.setString(3, part.getCategory() == null ? null : part.getCategory().trim());
            ps.setString(4, part.getCompatibleDevice() == null ? null : part.getCompatibleDevice().trim());
            ps.setBigDecimal(5, part.getUnitPrice());
            ps.setInt(6, part.getStockQty());
            ps.setInt(7, part.getReorderLevel());
            ps.setInt(8, part.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean restock(int partId, int addQty) throws SQLException {
        if (addQty <= 0) {
            throw new SQLException("Restock quantity must be greater than zero.");
        }
        String sql = "UPDATE spare_parts SET stock_qty = stock_qty + ? WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, addQty);
            ps.setInt(2, partId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isLinkedToRepairHistory(int partId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM repair_parts WHERE part_id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, partId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean delete(int partId) throws SQLException {
        if (isLinkedToRepairHistory(partId)) {
            throw new SQLException("Cannot delete spare part because it is linked to repair history. Use restock/update instead.");
        }
        String sql = "DELETE FROM spare_parts WHERE id = ?";
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, partId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<SparePart> findAll() throws SQLException {
        String sql = "SELECT id, part_code, part_name, category, compatible_device, unit_price, stock_qty, reorder_level " +
                "FROM spare_parts ORDER BY id DESC";
        List<SparePart> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<SparePart> search(String keyword, boolean onlyLowStock) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, part_code, part_name, category, compatible_device, unit_price, stock_qty, reorder_level " +
                        "FROM spare_parts WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (UPPER(part_code) LIKE ? OR LOWER(part_name) LIKE ? OR LOWER(category) LIKE ? OR LOWER(compatible_device) LIKE ?) ");
            String p = "%" + keyword.trim().toLowerCase() + "%";
            params.add("%" + keyword.trim().toUpperCase() + "%");
            params.add(p);
            params.add(p);
            params.add(p);
        }

        if (onlyLowStock) {
            sql.append("AND stock_qty <= reorder_level ");
        }

        sql.append("ORDER BY id DESC");

        List<SparePart> list = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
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

    private SparePart mapRow(ResultSet rs) throws SQLException {
        return new SparePart(
                rs.getInt("id"),
                rs.getString("part_code"),
                rs.getString("part_name"),
                rs.getString("category"),
                rs.getString("compatible_device"),
                rs.getBigDecimal("unit_price"),
                rs.getInt("stock_qty"),
                rs.getInt("reorder_level")
        );
    }
}