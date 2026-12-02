package lk.icet.retech.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import lk.icet.retech.model.Invoice;
import lk.icet.retech.service.InvoiceService;

import java.math.BigDecimal;
import java.sql.SQLException;

public class InvoiceController {

    @FXML private TextField txtInvoiceNumber;
    @FXML private TextField txtRepairJobId;
    @FXML private TextField txtSubtotal;
    @FXML private TextField txtDiscount;
    @FXML private TextField txtAmountPaid;
    @FXML private ComboBox<String> cmbPaymentMethod;
    @FXML private Label lblSummary;
    @FXML private Label lblStatus;

    @FXML private TableView<Invoice> tblInvoices;
    @FXML private TableColumn<Invoice, Integer> colId;
    @FXML private TableColumn<Invoice, String> colInvoiceNo;
    @FXML private TableColumn<Invoice, String> colJobCode;
    @FXML private TableColumn<Invoice, BigDecimal> colSubtotal;
    @FXML private TableColumn<Invoice, BigDecimal> colDiscount;
    @FXML private TableColumn<Invoice, BigDecimal> colTotal;
    @FXML private TableColumn<Invoice, BigDecimal> colPaid;
    @FXML private TableColumn<Invoice, BigDecimal> colChange;
    @FXML private TableColumn<Invoice, String> colMethod;
    @FXML private TableColumn<Invoice, String> colStatus;

    private final InvoiceService invoiceService = new InvoiceService();
    private final ObservableList<Invoice> invoiceList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbPaymentMethod.setItems(FXCollections.observableArrayList("CASH", "CARD", "BANK_TRANSFER"));
        cmbPaymentMethod.setValue("CASH");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colInvoiceNo.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        colJobCode.setCellValueFactory(new PropertyValueFactory<>("jobCode"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colDiscount.setCellValueFactory(new PropertyValueFactory<>("discount"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colPaid.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));
        colChange.setCellValueFactory(new PropertyValueFactory<>("changeAmount"));
        colMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        tblInvoices.setItems(invoiceList);
        loadInvoices();
    }

    private void loadInvoices() {
        try {
            invoiceList.setAll(invoiceService.getAllInvoices());
            setStatus("Loaded " + invoiceList.size() + " invoice(s).", false);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load invoices: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadInvoices();
    }

    @FXML
    private void handleCalculate() {
        try {
            BigDecimal subtotal = parseDecimal(txtSubtotal.getText(), "Subtotal", BigDecimal.ZERO);
            BigDecimal discount = parseDecimal(txtDiscount.getText(), "Discount", BigDecimal.ZERO);
            BigDecimal amountPaid = parseDecimal(txtAmountPaid.getText(), "Amount Paid", BigDecimal.ZERO);

            if (discount.compareTo(subtotal) > 0) {
                throw new IllegalArgumentException("Discount cannot exceed subtotal.");
            }

            BigDecimal total = subtotal.subtract(discount);
            BigDecimal change = amountPaid.compareTo(total) > 0 ? amountPaid.subtract(total) : BigDecimal.ZERO;
            String status = amountPaid.compareTo(total) >= 0 ? "PAID"
                    : (amountPaid.compareTo(BigDecimal.ZERO) > 0 ? "PARTIAL" : "UNPAID");

            lblSummary.setText("Total: " + total + " | Change: " + change + " | Status: " + status);
            setStatus("Calculation preview updated.", false);
        } catch (IllegalArgumentException e) {
            setStatus(e.getMessage(), true);
            showWarning("Validation Error", e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        try {
            int repairJobId;
            try {
                repairJobId = Integer.parseInt(txtRepairJobId.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Repair Job ID must be a valid whole number.");
            }

            BigDecimal subtotal = parseDecimal(txtSubtotal.getText(), "Subtotal", BigDecimal.ZERO);
            BigDecimal discount = parseDecimal(txtDiscount.getText(), "Discount", BigDecimal.ZERO);
            BigDecimal amountPaid = parseDecimal(txtAmountPaid.getText(), "Amount Paid", BigDecimal.ZERO);

            Invoice invoice = new Invoice(
                    txtInvoiceNumber.getText(),
                    repairJobId,
                    subtotal,
                    discount,
                    BigDecimal.ZERO,
                    amountPaid,
                    BigDecimal.ZERO,
                    cmbPaymentMethod.getValue(),
                    "UNPAID"
            );

            if (invoiceService.createInvoice(invoice)) {
                lblSummary.setText("Total: " + invoice.getTotalAmount()
                        + " | Change: " + invoice.getChangeAmount()
                        + " | Status: " + invoice.getPaymentStatus());
                loadInvoices();
                clearForm();
                setStatus("Invoice saved (" + invoice.getInvoiceNumber() + ").", false);
                showInfo("Success", "Invoice created successfully.");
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
        lblSummary.setText("");
        setStatus("Form cleared.", false);
    }

    private void clearForm() {
        txtInvoiceNumber.clear();
        txtRepairJobId.clear();
        txtSubtotal.clear();
        txtDiscount.clear();
        txtAmountPaid.clear();
        cmbPaymentMethod.setValue("CASH");
    }

    private BigDecimal parseDecimal(String text, String fieldName, BigDecimal defaultVal) {
        if (text == null || text.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            return new BigDecimal(text.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("Please enter a valid number for " + fieldName + ".");
        }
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
