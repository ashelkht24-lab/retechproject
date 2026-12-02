package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.SparePart;
import lk.icet.retech.service.SparePartService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Optional;

public class SparePartController {

    @FXML private CheckBox chkLowStock;
    @FXML private TextField txtSearch;

    @FXML private TextField txtPartId;
    @FXML private TextField txtPartCode;
    @FXML private TextField txtPartName;
    @FXML private TextField txtCategory;
    @FXML private TextField txtCompatibleDevice;
    @FXML private TextField txtUnitPrice;
    @FXML private TextField txtStockQty;
    @FXML private TextField txtReorderLevel;
    @FXML private TextField txtRestockQty;
    @FXML private Label lblStatus;

    @FXML private TableView<SparePart> tblParts;
    @FXML private TableColumn<SparePart, Integer> colId;
    @FXML private TableColumn<SparePart, String> colCode;
    @FXML private TableColumn<SparePart, String> colName;
    @FXML private TableColumn<SparePart, String> colCategory;
    @FXML private TableColumn<SparePart, String> colDevice;
    @FXML private TableColumn<SparePart, BigDecimal> colPrice;
    @FXML private TableColumn<SparePart, Integer> colStock;
    @FXML private TableColumn<SparePart, Integer> colReorder;

    private final SparePartService sparePartService = new SparePartService();
    private final ObservableList<SparePart> partList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("partCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("partName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDevice.setCellValueFactory(new PropertyValueFactory<>("compatibleDevice"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stockQty"));
        colReorder.setCellValueFactory(new PropertyValueFactory<>("reorderLevel"));

        tblParts.setItems(partList);
        loadParts();
    }

    private void loadParts() {
        try {
            partList.setAll(sparePartService.getAllParts());
            setStatus("Loaded " + partList.size() + " spare part(s).", false);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load spare parts: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            partList.setAll(sparePartService.searchParts(txtSearch.getText(), chkLowStock.isSelected()));
            setStatus("Showing " + partList.size() + " spare part(s).", false);
        } catch (SQLException e) {
            showError("Search Error", "Failed to search spare parts: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        chkLowStock.setSelected(false);
        loadParts();
    }

    @FXML
    private void handleAdd() {
        try {
            SparePart part = readForm(false);
            if (sparePartService.addPart(part)) {
                handleSearch();
                clearForm();
                setStatus("Spare part added (ID: " + part.getId() + ").", false);
                showInfo("Success", "Spare part added successfully.");
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
            showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        try {
            SparePart part = readForm(true);
            if (sparePartService.updatePart(part)) {
                handleSearch();
                setStatus("Spare part #" + part.getId() + " updated.", false);
                showInfo("Success", "Spare part updated successfully.");
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
            showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        String idText = txtPartId.getText();
        if (idText == null || idText.trim().isEmpty()) {
            showWarning("No Selection", "Please select a spare part from the table to delete.");
            return;
        }

        int partId = Integer.parseInt(idText.trim());
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Spare Part #" + partId + "?");
        confirm.setContentText("Are you sure you want to delete this spare part?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (sparePartService.deletePart(partId)) {
                    handleSearch();
                    clearForm();
                    setStatus("Spare part #" + partId + " deleted.", false);
                    showInfo("Deleted", "Spare part deleted successfully.");
                }
            } catch (IllegalArgumentException e) {
                setStatus(e.getMessage(), true);
                showWarning("Validation Error", e.getMessage());
            } catch (SQLException e) {
                setStatus(e.getMessage(), true);
                showError("Action Rejected", e.getMessage());
            }
        }
    }

    @FXML
    private void handleRestock() {
        String idText = txtPartId.getText();
        if (idText == null || idText.trim().isEmpty()) {
            showWarning("No Selection", "Please select a spare part from the table first.");
            return;
        }

        int partId = Integer.parseInt(idText.trim());
        int addQty;
        try {
            addQty = Integer.parseInt(txtRestockQty.getText().trim());
        } catch (NumberFormatException e) {
            showWarning("Invalid Quantity", "Please enter a valid whole number to restock.");
            return;
        }

        try {
            if (sparePartService.restockPart(partId, addQty)) {
                txtRestockQty.clear();
                handleSearch();
                setStatus("Restocked part #" + partId + " by +" + addQty + ".", false);
                showInfo("Restocked", "Stock updated by +" + addQty + ".");
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
            showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
        tblParts.getSelectionModel().clearSelection();
        setStatus("Form cleared.", false);
    }

    @FXML
    private void handleTableSelect() {
        SparePart selected = tblParts.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtPartId.setText(String.valueOf(selected.getId()));
            txtPartCode.setText(selected.getPartCode());
            txtPartName.setText(selected.getPartName());
            txtCategory.setText(selected.getCategory() == null ? "" : selected.getCategory());
            txtCompatibleDevice.setText(selected.getCompatibleDevice() == null ? "" : selected.getCompatibleDevice());
            txtUnitPrice.setText(selected.getUnitPrice() == null ? "" : selected.getUnitPrice().toPlainString());
            txtStockQty.setText(String.valueOf(selected.getStockQty()));
            txtReorderLevel.setText(String.valueOf(selected.getReorderLevel()));
            setStatus("Selected part #" + selected.getId()
                    + (selected.isLowStock() ? " [LOW STOCK]" : ""), selected.isLowStock());
        }
    }

    private SparePart readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtPartId.getText();
            if (idText == null || idText.trim().isEmpty()) {
                throw new IllegalArgumentException("Please select a spare part from the table first.");
            }
            id = Integer.parseInt(idText.trim());
        }

        BigDecimal unitPrice;
        int stockQty;
        int reorderLevel;
        try {
            unitPrice = new BigDecimal(txtUnitPrice.getText().trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Please enter a valid unit price (e.g. 1500.00).");
        }
        try {
            stockQty = Integer.parseInt(txtStockQty.getText().trim());
            reorderLevel = Integer.parseInt(txtReorderLevel.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stock quantity and reorder level must be whole numbers.");
        }

        SparePart part = new SparePart(
                txtPartCode.getText(),
                txtPartName.getText(),
                txtCategory.getText(),
                txtCompatibleDevice.getText(),
                unitPrice,
                stockQty,
                reorderLevel
        );
        part.setId(id);
        return part;
    }

    private void clearForm() {
        txtPartId.clear();
        txtPartCode.clear();
        txtPartName.clear();
        txtCategory.clear();
        txtCompatibleDevice.clear();
        txtUnitPrice.clear();
        txtStockQty.clear();
        txtReorderLevel.clear();
        txtRestockQty.clear();
    }

    private void setStatus(String message, boolean isError) {
        lblStatus.setText(message);
        lblStatus.setStyle(isError
                ? "-fx-text-fill: #c62828; -fx-font-weight: bold;"
                : "-fx-text-fill: #2e7d32;");
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showWarning(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}