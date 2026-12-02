package lk.icet.retech.service;

import lk.icet.retech.dao.InvoiceDAO;
import lk.icet.retech.model.Invoice;
import lk.icet.retech.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class InvoiceService {
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    public boolean createInvoice(Invoice invoice) throws SQLException {
        if (invoice == null) {
            throw new IllegalArgumentException("Invoice details are required.");
        }
        if (ValidationUtil.isBlank(invoice.getInvoiceNumber())) {
            throw new IllegalArgumentException("Invoice number is required.");
        }
        if (invoice.getRepairJobId() <= 0) {
            throw new IllegalArgumentException("Please select a valid Repair Job.");
        }

        BigDecimal subtotal = invoice.getSubtotal() == null ? BigDecimal.ZERO : invoice.getSubtotal();
        BigDecimal discount = invoice.getDiscount() == null ? BigDecimal.ZERO : invoice.getDiscount();
        BigDecimal amountPaid = invoice.getAmountPaid() == null ? BigDecimal.ZERO : invoice.getAmountPaid();

        if (!ValidationUtil.isNonNegative(subtotal) || subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Subtotal must be greater than 0.");
        }
        if (!ValidationUtil.isNonNegative(discount)) {
            throw new IllegalArgumentException("Discount cannot be negative.");
        }
        if (discount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed subtotal.");
        }
        if (!ValidationUtil.isNonNegative(amountPaid)) {
            throw new IllegalArgumentException("Amount paid cannot be negative.");
        }

        BigDecimal totalAmount = subtotal.subtract(discount);
        BigDecimal changeAmount = amountPaid.compareTo(totalAmount) > 0
                ? amountPaid.subtract(totalAmount)
                : BigDecimal.ZERO;

        String paymentStatus;
        if (amountPaid.compareTo(totalAmount) >= 0) {
            paymentStatus = "PAID";
        } else if (amountPaid.compareTo(BigDecimal.ZERO) > 0) {
            paymentStatus = "PARTIAL";
        } else {
            paymentStatus = "UNPAID";
        }

        if (ValidationUtil.isBlank(invoice.getPaymentMethod())) {
            invoice.setPaymentMethod("CASH");
        }

        invoice.setSubtotal(subtotal);
        invoice.setDiscount(discount);
        invoice.setTotalAmount(totalAmount);
        invoice.setAmountPaid(amountPaid);
        invoice.setChangeAmount(changeAmount);
        invoice.setPaymentStatus(paymentStatus);

        return invoiceDAO.save(invoice);
    }

    public List<Invoice> getAllInvoices() throws SQLException {
        return invoiceDAO.findAll();
    }
}
