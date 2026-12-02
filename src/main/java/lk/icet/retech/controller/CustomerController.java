package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.Customer;
import lk.icet.retech.service.CustomerService;

import java.sql.SQLException;
import java.util.Optional;

public class CustomerController {

    @FXML private TextField txtSearch;
    @FXML private TextField txtCustomerId;
    @FXML private TextField txtFullName;
    @FXML private TextField txtPhone;
    @FXML private TextField txtEmail;
    @FXML private TextArea txtAddress;
    @FXML private Label lblStatus;

    @FXML private TableView<Customer> tblCustomers;
    @FXML private TableColumn<Customer, Integer> colId;
    @FXML private TableColumn<Customer, String> colName;
    @FXML private TableColumn<Customer, String> colPhone;
    @FXML private TableColumn<Customer, String> colEmail;
    @FXML private TableColumn<Customer, String> colAddress;

    private final CustomerService customerService = new CustomerService();
    private final ObservableList<Customer> customerList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        tblCustomers.setItems(customerList);
        loadCustomers();
    }

    private void loadCustomers() {
        try {
            customerList.setAll(customerService.getAllCustomers());
            setStatus("Loaded " + customerList.size() + " customer(s).", false);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load customers: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            customerList.setAll(customerService.searchCustomers(txtSearch.getText()));
            setStatus("Showing " + customerList.size() + " matching customer(s).", false);
        } catch (SQLException e) {
            showError("Search Error", "Failed to search customers: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        loadCustomers();
    }

    @FXML
    private void handleAdd() {
        try {
            Customer customer = readForm(false);
            if (customerService.addCustomer(customer)) {
                loadCustomers();
                clearForm();
                setStatus("Customer added successfully (ID: " + customer.getId() + ").", false);
                showInfo("Success", "Customer added successfully.");
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
            showError("Database Error", "Could not add customer: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        try {
            Customer customer = readForm(true);
            if (customerService.updateCustomer(customer)) {
                loadCustomers();
                setStatus("Customer #" + customer.getId() + " updated successfully.", false);
                showInfo("Success", "Customer updated successfully.");
            } else {
                setStatus("No customer record was updated.", true);
            }
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        } catch (SQLException e) {
            setStatus(e.getMessage(), true);
            showError("Database Error", "Could not update customer: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        String idText = txtCustomerId.getText();
        if (idText == null || idText.trim().isEmpty()) {
            showWarning("No Selection", "Please select a customer from the table to delete.");
            return;
        }

        int customerId = Integer.parseInt(idText.trim());
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Customer #" + customerId + "?");
        confirm.setContentText("Are you sure you want to delete this customer?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (customerService.deleteCustomer(customerId)) {
                    loadCustomers();
                    clearForm();
                    setStatus("Customer #" + customerId + " deleted.", false);
                    showInfo("Deleted", "Customer deleted successfully.");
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
        tblCustomers.getSelectionModel().clearSelection();
        setStatus("Form cleared.", false);
    }

    @FXML
    private void handleTableSelect() {
        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();
        if (selected != null) {
            txtCustomerId.setText(String.valueOf(selected.getId()));
            txtFullName.setText(selected.getFullName());
            txtPhone.setText(selected.getPhone());
            txtEmail.setText(selected.getEmail() == null ? "" : selected.getEmail());
            txtAddress.setText(selected.getAddress() == null ? "" : selected.getAddress());
            setStatus("Selected customer #" + selected.getId(), false);
        }
    }

    private Customer readForm(boolean requireId) {
        int id = 0;
        if (requireId) {
            String idText = txtCustomerId.getText();
            if (idText == null || idText.trim().isEmpty()) {
                throw new IllegalArgumentException("Please select a customer from the table first.");
            }
            id = Integer.parseInt(idText.trim());
        }
        Customer c = new Customer(
                txtFullName.getText(),
                txtPhone.getText(),
                txtEmail.getText(),
                txtAddress.getText()
        );
        c.setId(id);
        return c;
    }

    private void clearForm() {
        txtCustomerId.clear();
        txtFullName.clear();
        txtPhone.clear();
        txtEmail.clear();
        txtAddress.clear();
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