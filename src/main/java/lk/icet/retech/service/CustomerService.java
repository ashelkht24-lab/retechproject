package lk.icet.retech.service;

import lk.icet.retech.dao.CustomerDAO;
import lk.icet.retech.model.Customer;
import lk.icet.retech.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public boolean addCustomer(Customer customer) throws SQLException {
        validateCustomer(customer, false);
        return customerDAO.save(customer);
    }

    public boolean updateCustomer(Customer customer) throws SQLException {
        validateCustomer(customer, true);
        return customerDAO.update(customer);
    }

    public boolean deleteCustomer(int customerId) throws SQLException {
        if (customerId <= 0) {
            throw new IllegalArgumentException("Please select a valid customer to delete.");
        }
        return customerDAO.delete(customerId);
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.findAll();
    }

    public List<Customer> searchCustomers(String keyword) throws SQLException {
        if (ValidationUtil.isBlank(keyword)) {
            return customerDAO.findAll();
        }
        return customerDAO.search(keyword);
    }

    private void validateCustomer(Customer customer, boolean requireId) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer details are missing.");
        }
        if (requireId && customer.getId() <= 0) {
            throw new IllegalArgumentException("Please select a customer record first.");
        }
        if (ValidationUtil.isBlank(customer.getFullName())) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (ValidationUtil.isBlank(customer.getPhone()) || !ValidationUtil.isValidPhone(customer.getPhone())) {
            throw new IllegalArgumentException("Please enter a valid phone number.");
        }
        if (!ValidationUtil.isValidEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }
}
