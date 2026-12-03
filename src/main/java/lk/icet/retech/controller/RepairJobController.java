package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.RepairJob;
import lk.icet.retech.model.RepairPartUsage;
import lk.icet.retech.service.RepairJobService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

public class RepairJobController {

    // Top Search & Filter Controls
    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private TextField txtSearch;

    // Left Form Controls (matching repair-job-view.fxml)
    @FXML private TextField txtJobId;
    @FXML private TextField txtJobCode;
    @FXML private TextField txtCustomerId;
    @FXML private TextField txtDeviceType;
    @FXML private TextField txtDeviceModel;
    @FXML private TextField txtSerialNumber;
    @FXML private TextField txtIssueDescription;
    @FXML private TextField txtAssignedTechnician;
    @FXML private TextArea txtDiagnosisNotes;
    @FXML private DatePicker dpEstimatedDate;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtLaborFee;
    @FXML private Label lblStatus;

    // Right Table Controls (matching repair-job-view.fxml)
    @FXML private TableView<RepairJob> tblJobs;
    @FXML private TableColumn<RepairJob, String> colId;
    @FXML private TableColumn<RepairJob, String> colJobCode;
    @FXML private TableColumn<RepairJob, String> colCustomer;
    @FXML private TableColumn<RepairJob, String> colDevice;
    @FXML private TableColumn<RepairJob, String> colTechnician;
    @FXML private TableColumn<RepairJob, LocalDate> colEstDate;
    @FXML private TableColumn<RepairJob, String> colStatus;
    @FXML private TableColumn<RepairJob, BigDecimal> colLaborFee;

    private final RepairJobService repairJobService = new RepairJobService();
    private final ObservableList<RepairPartUsage> selectedParts = FXCollections.observableArrayList();
    private final ObservableList<RepairJob> repairJobs = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (cmbStatus != null) {
            cmbStatus.setItems(FXCollections.observableArrayList("PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"));
            cmbStatus.getSelectionModel().selectFirst();
        }
        if (cmbStatusFilter != null) {
            cmbStatusFilter.setItems(FXCollections.observableArrayList("ALL", "PENDING", "IN_PROGRESS", "COMPLETED", "CANCELLED"));
            cmbStatusFilter.getSelectionModel().selectFirst();
        }

        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("repairId"));
        if (colJobCode != null) colJobCode.setCellValueFactory(new PropertyValueFactory<>("repairId"));
        if (colCustomer != null) colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        if (colDevice != null) colDevice.setCellValueFactory(new PropertyValueFactory<>("deviceModel"));
        if (colTechnician != null) colTechnician.setCellValueFactory(new PropertyValueFactory<>("assignedTechnician"));
        if (colEstDate != null) colEstDate.setCellValueFactory(new PropertyValueFactory<>("estimatedDate"));
        if (colStatus != null) colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        if (colLaborFee != null) colLaborFee.setCellValueFactory(new PropertyValueFactory<>("laborCharge"));
        if (tblJobs != null) tblJobs.setItems(repairJobs);

        loadRepairs();
    }

    @FXML
    private void handleSearch() {
        String keyword = (txtSearch != null && txtSearch.getText() != null)
                ? txtSearch.getText().trim().toLowerCase()
                : "";
        String statusFilter = (cmbStatusFilter != null && cmbStatusFilter.getValue() != null)
                ? cmbStatusFilter.getValue()
                : "ALL";

        try {
            ObservableList<RepairJob> all = FXCollections.observableArrayList(repairJobService.getAllRepairJobs());
            ObservableList<RepairJob> filtered = all.filtered(job -> {
                boolean statusMatch = "ALL".equalsIgnoreCase(statusFilter)
                        || (job.getStatus() != null && statusFilter.equalsIgnoreCase(job.getStatus()));
                boolean textMatch = keyword.isEmpty()
                        || (job.getRepairId() != null && job.getRepairId().toLowerCase().contains(keyword))
                        || (job.getCustomerId() != null && job.getCustomerId().toLowerCase().contains(keyword))
                        || (job.getDeviceModel() != null && job.getDeviceModel().toLowerCase().contains(keyword));
                return statusMatch && textMatch;
            });
            repairJobs.setAll(filtered);
            setStatusMessage("Showing " + filtered.size() + " repair job(s).");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Search Error", e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        if (txtSearch != null) txtSearch.clear();
        if (cmbStatusFilter != null && !cmbStatusFilter.getItems().isEmpty()) {
            cmbStatusFilter.getSelectionModel().selectFirst();
        }
        loadRepairs();
    }

    @FXML
    private void handleAdd() {
        handleSaveRepair();
    }

    @FXML
    private void handleUpdate() {
        try {
            String jobCode = getTrimmedText(txtJobCode);
            String customerId = getTrimmedText(txtCustomerId);
            String deviceModel = getTrimmedText(txtDeviceModel);
            String issue = getTrimmedText(txtIssueDescription);
            BigDecimal labor = parseLaborFee();
            String status = (cmbStatus != null && cmbStatus.getValue() != null) ? cmbStatus.getValue() : "PENDING";

            if (jobCode.isEmpty() || customerId.isEmpty() || deviceModel.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Fields", "Job Code, Customer ID, and Device Model are required.");
                return;
            }

            if ("CANCELLED".equalsIgnoreCase(status)) {
                if (repairJobService.cancelRepairAndRestoreStock(jobCode)) {
                    showAlert(Alert.AlertType.INFORMATION, "Cancelled & Restored",
                            "Repair marked as CANCELLED and spare part stock restored.");
                    loadRepairs();
                }
                return;
            }

            RepairJob updatedJob = new RepairJob(
                    jobCode, customerId, deviceModel, issue,
                    labor, BigDecimal.ZERO, status, new ArrayList<>(selectedParts)
            );
            if (repairJobService.processRepairIntake(updatedJob)) {
                showAlert(Alert.AlertType.INFORMATION, "Updated", "Repair job updated.");
                loadRepairs();
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Update Failed", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        RepairJob selected = getSelectedJob();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Select a repair job to cancel/delete.");
            return;
        }
        handleCancelRepair();
    }

    @FXML
    private void handleClear() {
        clearInputs();
        setStatusMessage("Form cleared.");
    }

    @FXML
    private void handleTableSelect() {
        RepairJob selected = getSelectedJob();
        if (selected == null) return;

        if (txtJobCode != null && selected.getRepairId() != null) {
            txtJobCode.setText(selected.getRepairId());
        }
        if (txtCustomerId != null && selected.getCustomerId() != null) {
            txtCustomerId.setText(selected.getCustomerId());
        }
        if (txtDeviceModel != null && selected.getDeviceModel() != null) {
            txtDeviceModel.setText(selected.getDeviceModel());
        }
        if (txtLaborFee != null && selected.getLaborCharge() != null) {
            txtLaborFee.setText(selected.getLaborCharge().toString());
        }
        if (cmbStatus != null && selected.getStatus() != null) {
            cmbStatus.setValue(selected.getStatus());
        }
    }

    private void handleSaveRepair() {
        try {
            String repairId = getTrimmedText(txtJobCode);
            String customerId = getTrimmedText(txtCustomerId);
            String deviceModel = getTrimmedText(txtDeviceModel);
            String issue = getTrimmedText(txtIssueDescription);
            BigDecimal labor = parseLaborFee();
            String status = (cmbStatus != null && cmbStatus.getValue() != null) ? cmbStatus.getValue() : "PENDING";

            if (repairId.isEmpty() || customerId.isEmpty() || deviceModel.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Fields", "Job Code, Customer ID, and Device Model are required.");
                return;
            }

            RepairJob job = new RepairJob(
                    repairId, customerId, deviceModel, issue,
                    labor, BigDecimal.ZERO, status, new ArrayList<>(selectedParts)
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

    private void handleCancelRepair() {
        RepairJob selected = getSelectedJob();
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

    private RepairJob getSelectedJob() {
        return tblJobs != null ? tblJobs.getSelectionModel().getSelectedItem() : null;
    }

    private String getTrimmedText(TextInputControl field) {
        return (field != null && field.getText() != null) ? field.getText().trim() : "";
    }

    private BigDecimal parseLaborFee() {
        String raw = getTrimmedText(txtLaborFee);
        return raw.isEmpty() ? BigDecimal.ZERO : new BigDecimal(raw);
    }

    private void setStatusMessage(String msg) {
        if (lblStatus != null) {
            lblStatus.setText(msg);
        }
    }

    private void loadRepairs() {
        try {
            repairJobs.setAll(repairJobService.getAllRepairJobs());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    private void clearInputs() {
        if (txtJobId != null) txtJobId.clear();
        if (txtJobCode != null) txtJobCode.clear();
        if (txtCustomerId != null) txtCustomerId.clear();
        if (txtDeviceType != null) txtDeviceType.clear();
        if (txtDeviceModel != null) txtDeviceModel.clear();
        if (txtSerialNumber != null) txtSerialNumber.clear();
        if (txtIssueDescription != null) txtIssueDescription.clear();
        if (txtAssignedTechnician != null) txtAssignedTechnician.clear();
        if (txtDiagnosisNotes != null) txtDiagnosisNotes.clear();
        if (dpEstimatedDate != null) dpEstimatedDate.setValue(null);
        if (txtLaborFee != null) txtLaborFee.clear();
        selectedParts.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}