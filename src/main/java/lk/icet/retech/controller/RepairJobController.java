package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.RepairJob;
import lk.icet.retech.service.RepairJobService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class RepairJobController {

    @FXML private ComboBox<String> cmbStatusFilter;
    @FXML private TextField txtSearch;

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

    @FXML private TableView<RepairJob> tblJobs;
    @FXML private TableColumn<RepairJob, Integer> colId;
    @FXML private TableColumn<RepairJob, String> colJobCode;
    @FXML private TableColumn<RepairJob, String> colCustomer;
    @FXML private TableColumn<RepairJob, String> colDevice;
    @FXML private TableColumn<RepairJob, String> colTechnician;
    @FXML private TableColumn<RepairJob, LocalDate> colEstDate;
    @FXML private TableColumn<RepairJob, String> colStatus;
    @FXML private TableColumn<RepairJob, BigDecimal> colLaborFee;

    private final RepairJobService repairJobService = new RepairJobService();
    private final ObservableList<RepairJob> jobList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbStatus.setItems(FXCollections.observableArrayList(
                "PENDING", "IN_PROGRESS", "COMPLETED", "DELIVERED", "CANCELLED"
        ));
        cmbStatus.setValue("PENDING");

        cmbStatusFilter.setItems(FXCollections.observableArrayList(
                "ALL", "PENDING", "IN_PROGRESS", "COMPLETED", "DELIVERED", "CANCELLED"
        ));
        cmbStatusFilter.setValue("ALL");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colJobCode.setCellValueFactory(new PropertyValueFactory<>("jobCode"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colDevice.setCellValueFactory(new PropertyValueFactory<>("deviceModel"));
        colTechnician.setCellValueFactory(new PropertyValueFactory<>("assignedTechnician"));
        colEstDate.setCellValueFactory(new PropertyValueFactory<>("estimatedCompletionDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colLaborFee.setCellValueFactory(new PropertyValueFactory<>("laborFee"));

        tblJobs.setItems(jobList);
        loadJobs();
    }

    private void loadJobs() {
        try {
            jobList.setAll(repairJobService.getAllJobs());
            setStatus("Loaded " + jobList.size() + " repair job(s).", false);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load repair jobs: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            jobList.setAll(repairJobService.searchJobs(txtSearch.getText(), cmbStatusFilter.getValue()));
            setStatus("Showing " + jobList.size() + " repair job(s).", false);
        } catch (SQLException e) {
            showError("Search Error", "Failed to search repair jobs: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        cmbStatusFilter.setValue("ALL");
        loadJobs();
    }

    @FXML
    private void handleAdd() {
        try {
            RepairJob job = readForm(false);
            if (repairJobService.createJob(job)) {
                handleSearch();
                clearForm();
                setStatus("Repair job added (ID: " + job.getId() + ").", false);
                showInfo("Success", "Repair job created successfully.");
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
            RepairJob job = readForm(true);
            if (repairJobService.updateJob(job)) {
                handleSearch();
                setStatus("Repair job #" + job.getId() + " updated.", false);
                showInfo("Success", "Repair job updated successfully.");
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
        String idText = txtJobId.getText();
        if (idText == null || idText.trim().isEmpty()) {
            showWarning("No Selection", "Please select a repair job from the table to delete.");
            return;
        }

        int jobId = Integer.parseInt(idText.trim());
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Repair Job #" + jobId + "?");
        confirm.setContentText("Are you sure you want to delete this repair job?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (repairJobService.deleteJob(jobId)) {
                    handleSearch();
                    clearForm();
                    setStatus("Repair job #" + jobId + " deleted.", false);
                    showInfo("Deleted", "Repair job deleted successfully.");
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
    private void handleClear() {
        clearForm();
        tblJobs.getSelectionModel().clearSelection();
        setStatus("Form cleared.", false);
    }

    @FXML
    private void handleTableSelect() {
        RepairJob selected = tblJobs.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtJobId.setText(String.valueOf(selected.getId()));
            txtJobCode.setText(selected.getJobCode());
            txtCustomerId.setText(String.valueOf(selected.getCustomerId()));
            txtDeviceType.setText(selected.getDeviceType());
            txtDeviceModel.setText(selected.getDeviceModel());
            txtSerialNumber.setText(selected.getSerialNumber() == null ? "" : selected.getSerialNumber());
            txtIssueDescription.setText(selected.getIssueDescription());
            txtAssignedTechnician.setText(selected.getAssignedTechnician() == null ? "" : selected.getAssignedTechnician());
            txtDiagnosisNotes.setText(selected.getDiagnosisNotes() == null ? "" : selected.getDiagnosisNotes());
            dpEstimatedDate.setValue(selected.getEstimatedCompletionDate());
            cmbStatus.setValue(selected.getStatus() == null ? "PENDING" : selected.getStatus());
            txtLaborFee.setText(selected.getLaborFee() == null ? "0.00" : selected.getLaborFee().toPlainString());
            setStatus("Selected job #" + selected.getId() + " (" + selected.getJobCode() + ").", false);
        }
    }

    private RepairJob readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtJobId.getText();
            if (idText == null || idText.trim().isEmpty()) {
                throw new IllegalArgumentException("Please select a repair job from the table first.");
            }
            id = Integer.parseInt(idText.trim());
        }

        int customerId;
        try {
            customerId = Integer.parseInt(txtCustomerId.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Customer ID must be a valid whole number.");
        }

        BigDecimal laborFee;
        try {
            String feeText = txtLaborFee.getText().trim();
            laborFee = feeText.isEmpty() ? BigDecimal.ZERO : new BigDecimal(feeText);
        } catch (Exception e) {
            throw new IllegalArgumentException("Please enter a valid labor fee (e.g. 3500.00).");
        }

        RepairJob job = new RepairJob(
                txtJobCode.getText(),
                customerId,
                txtDeviceType.getText(),
                txtDeviceModel.getText(),
                txtSerialNumber.getText(),
                txtIssueDescription.getText(),
                txtAssignedTechnician.getText(),
                txtDiagnosisNotes.getText(),
                dpEstimatedDate.getValue(),
                cmbStatus.getValue(),
                laborFee
        );
        job.setId(id);
        return job;
    }

    private void clearForm() {
        txtJobId.clear();
        txtJobCode.clear();
        txtCustomerId.clear();
        txtDeviceType.clear();
        txtDeviceModel.clear();
        txtSerialNumber.clear();
        txtIssueDescription.clear();
        txtAssignedTechnician.clear();
        txtDiagnosisNotes.clear();
        dpEstimatedDate.setValue(null);
        cmbStatus.setValue("PENDING");
        txtLaborFee.clear();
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