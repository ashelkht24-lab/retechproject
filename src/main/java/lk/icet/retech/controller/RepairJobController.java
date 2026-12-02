package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.RepairJob;
import lk.icet.retech.model.RepairPartUsage;
import lk.icet.retech.service.RepairJobService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

public class RepairJobController {

    @FXML private TextField txtRepairId;
    @FXML private TextField txtCustomerId;
    @FXML private TextField txtDeviceModel;
    @FXML private TextField txtLaborCharge;
    @FXML private TextField txtIssue;

    @FXML private TextField txtPartId;
    @FXML private TextField txtPartName;
    @FXML private TextField txtUnitPrice;
    @FXML private TextField txtQty;

    @FXML private TableView<RepairPartUsage> tblSelectedParts;
    @FXML private TableColumn<RepairPartUsage, String> colPartId;
    @FXML private TableColumn<RepairPartUsage, String> colPartName;
    @FXML private TableColumn<RepairPartUsage, Integer> colQty;
    @FXML private TableColumn<RepairPartUsage, BigDecimal> colUnitPriceAtIssue;
    @FXML private TableColumn<RepairPartUsage, BigDecimal> colLineTotal;

    @FXML private Label lblTotalAmount;

    @FXML private TableView<RepairJob> tblRepairs;
    @FXML private TableColumn<RepairJob, String> colRepairId;
    @FXML private TableColumn<RepairJob, String> colCustomerId;
    @FXML private TableColumn<RepairJob, String> colDeviceModel;
    @FXML private TableColumn<RepairJob, BigDecimal> colLaborCharge;
    @FXML private TableColumn<RepairJob, BigDecimal> colTotalAmount;
    @FXML private TableColumn<RepairJob, String> colStatus;

    private final RepairJobService repairJobService = new RepairJobService();
    private final ObservableList<RepairPartUsage> selectedParts = FXCollections.observableArrayList();
    private final ObservableList<RepairJob> repairJobs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colPartId.setCellValueFactory(new PropertyValueFactory<>("partId"));
        colPartName.setCellValueFactory(new PropertyValueFactory<>("partName"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("qtyUsed"));
        colUnitPriceAtIssue.setCellValueFactory(new PropertyValueFactory<>("unitPriceAtIssue"));
        colLineTotal.setCellValueFactory(new PropertyValueFactory<>("lineTotal"));
        tblSelectedParts.setItems(selectedParts);

        colRepairId.setCellValueFactory(new PropertyValueFactory<>("repairId"));
        colCustomerId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colDeviceModel.setCellValueFactory(new PropertyValueFactory<>("deviceModel"));
        colLaborCharge.setCellValueFactory(new PropertyValueFactory<>("laborCharge"));
        colTotalAmount.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        tblRepairs.setItems(repairJobs);

        loadRepairs();
    }

    @FXML
    private void handleAddPart() {
        try {
            String partId = txtPartId.getText().trim();
            String partName = txtPartName.getText().trim();
            BigDecimal unitPrice = new BigDecimal(txtUnitPrice.getText().trim());
            int qty = Integer.parseInt(txtQty.getText().trim());

            if (partId.isEmpty() || qty <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation", "Enter a valid Part ID and quantity (> 0).");
                return;
            }

            selectedParts.add(new RepairPartUsage(txtRepairId.getText().trim(), partId, partName, qty, unitPrice));
            recalculateTotal();

            txtPartId.clear();
            txtPartName.clear();
            txtUnitPrice.clear();
            txtQty.clear();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Enter valid numeric values for Unit Price and Qty.");
        }
    }

    @FXML
    private void handleSaveRepair() {
        try {
            String repairId = txtRepairId.getText().trim();
            String customerId = txtCustomerId.getText().trim();
            String deviceModel = txtDeviceModel.getText().trim();
            String issue = txtIssue.getText().trim();
            BigDecimal labor = txtLaborCharge.getText().trim().isEmpty()
                    ? BigDecimal.ZERO
                    : new BigDecimal(txtLaborCharge.getText().trim());

            if (repairId.isEmpty() || customerId.isEmpty() || deviceModel.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Fields", "Repair ID, Customer ID, and Device Model are required.");
                return;
            }

            RepairJob job = new RepairJob(
                    repairId, customerId, deviceModel, issue,
                    labor, BigDecimal.ZERO, "PENDING", new ArrayList<>(selectedParts)
            );

            if (repairJobService.processRepairIntake(job)) {
                showAlert(Alert.AlertType.INFORMATION, "Committed",
                        "Repair intake saved, spare part stock deducted, and unit_price_at_issue recorded.");
                clearInputs();
                loadRepairs();
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Transaction Rolled Back", e.getMessage());
        }
    }

    @FXML
    private void handleCancelRepair() {
        RepairJob selected = tblRepairs.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a repair record to cancel.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Cancel repair " + selected.getRepairId() + " and restore issued spare part stock?");
        Optional<ButtonType> choice = alert.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            try {
                if (repairJobService.cancelRepairAndRestoreStock(selected.getRepairId())) {
                    showAlert(Alert.AlertType.INFORMATION, "Cancelled & Restored",
                            "Repair marked as CANCELLED and spare part stock restored.");
                    loadRepairs();
                }
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Cancellation Rolled Back", e.getMessage());
            }
        }
    }

    private void loadRepairs() {
        try {
            repairJobs.setAll(repairJobService.getAllRepairJobs());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    private void recalculateTotal() {
        BigDecimal labor = BigDecimal.ZERO;
        try {
            if (!txtLaborCharge.getText().trim().isEmpty()) {
                labor = new BigDecimal(txtLaborCharge.getText().trim());
            }
        } catch (NumberFormatException ignored) {}

        BigDecimal partsSum = selectedParts.stream()
                .map(RepairPartUsage::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        lblTotalAmount.setText("Total: " + labor.add(partsSum));
    }

    private void clearInputs() {
        txtRepairId.clear();
        txtCustomerId.clear();
        txtDeviceModel.clear();
        txtLaborCharge.clear();
        txtIssue.clear();
        selectedParts.clear();
        lblTotalAmount.setText("Total: 0.00");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void handleResetSearch(ActionEvent actionEvent) {
    }
}
