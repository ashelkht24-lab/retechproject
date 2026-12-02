package lk.icet.retech.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;

public class MainDashboardController {

    @FXML private StackPane contentArea;
    @FXML private Label lblActiveSection;

    @FXML private Button btnCustomers;
    @FXML private Button btnSpareParts;
    @FXML private Button btnRepairJobs;
    @FXML private Button btnInvoices;

    private static final String DEFAULT_BTN_STYLE =
            "-fx-background-color: #334155; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 14;";
    private static final String ACTIVE_BTN_STYLE =
            "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 14;";

    @FXML
    public void initialize() {
        showCustomers();
    }

    @FXML
    private void showCustomers() {
        setActiveButton(btnCustomers, "Customers Management");
        loadView("/lk/icet/retech/Customer-view.fxml");
    }

    @FXML
    private void showSpareParts() {
        setActiveButton(btnSpareParts, "Spare Parts Management");
        // ඔබේ resources folder එකේ ඇති exact Spare Parts FXML නම මෙතැනට ගැළපෙන බව බලන්න
        loadView("/lk/icet/retech/spare-part-view.fxml");
    }

    @FXML
    private void showRepairJobs() {
        setActiveButton(btnRepairJobs, "Repair Jobs Management");
        loadView("/lk/icet/retech/repair-job-view.fxml");
    }

    @FXML
    private void showInvoices() {
        setActiveButton(btnInvoices, "Billing & Invoices");
        loadView("/lk/icet/retech/invoice-view.fxml");
    }

    private void setActiveButton(Button activeBtn, String sectionTitle) {
        btnCustomers.setStyle(DEFAULT_BTN_STYLE);
        btnSpareParts.setStyle(DEFAULT_BTN_STYLE);
        btnRepairJobs.setStyle(DEFAULT_BTN_STYLE);
        btnInvoices.setStyle(DEFAULT_BTN_STYLE);

        activeBtn.setStyle(ACTIVE_BTN_STYLE);
        lblActiveSection.setText("Active Module: " + sectionTitle);
    }

    private void loadView(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                throw new IOException("FXML file not found at: " + fxmlPath);
            }
            Parent view = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText("Failed to load screen");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}