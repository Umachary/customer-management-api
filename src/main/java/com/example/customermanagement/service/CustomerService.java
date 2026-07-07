package com.example.customermanagement.service;
import com.example.customermanagement.dto.*;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
public interface CustomerService {
    CustomerResponse createCustomer(CreateCustomerRequest request);
    CustomerResponse getCustomerById(Long id);
    CustomerResponse getCustomerByEmail(String email);
    CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request);
    void deleteCustomer(Long id);
    PagedResponse<CustomerSummaryResponse> getAllCustomers(Pageable pageable);
    PagedResponse<CustomerSummaryResponse> searchCustomers(String search, CustomerStatus status, CustomerTier tier, Pageable pageable);
    CustomerTier calculateTier(Double annualSpend);
    CustomerTier calculateTier(Double annualSpend, LocalDateTime lastPurchaseAt);
}
