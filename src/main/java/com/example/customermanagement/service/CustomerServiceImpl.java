package com.example.customermanagement.service;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.customermanagement.dto.CreateCustomerRequest;
import com.example.customermanagement.dto.CustomerResponse;
import com.example.customermanagement.dto.CustomerSummaryResponse;
import com.example.customermanagement.dto.PagedResponse;
import com.example.customermanagement.dto.UpdateCustomerRequest;
import com.example.customermanagement.entity.Customer;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import com.example.customermanagement.exception.CustomerNotFoundException;
import com.example.customermanagement.exception.DuplicateEmailException;
import com.example.customermanagement.mapper.CustomerMapper;
import com.example.customermanagement.repository.CustomerRepository;

@Service
@Transactional(readOnly = true)
public class CustomerServiceImpl implements CustomerService {
    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail()))
            throw new DuplicateEmailException(request.getEmail());
        Customer customer = customerMapper.toEntity(request);
        customer.setStatus(request.getStatus() != null ? request.getStatus() : CustomerStatus.ACTIVE);
        Customer saved = customerRepository.save(customer);
        log.info("Created customer id={} tier={}", saved.getId(), dynamicTier(saved));
        return toResponse(saved);
    }

    @Override
    public CustomerResponse getCustomerById(Long id) {
        log.debug("Retrieving customer by id={}", id);
        return toResponse(findOrThrow(id));
    }

    @Override
    public CustomerResponse getCustomerByEmail(String email) {
        log.debug("Retrieving customer by email={}", email);
        return toResponse(customerRepository.findByEmail(email)
            .orElseThrow(() -> new CustomerNotFoundException(email)));
    }

    @Override @Transactional
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        log.info("Updating customer id={} email={} annualSpend={} status={}", id, request.getEmail(), request.getAnnualSpend(), request.getStatus());
        Customer c = findOrThrow(id);
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(c.getEmail())
                && customerRepository.existsByEmailAndIdNot(request.getEmail(), id))
            throw new DuplicateEmailException(request.getEmail());
        customerMapper.updateCustomerFromRequest(request, c);
        if (request.getStatus() != null) c.setStatus(request.getStatus());
        return toResponse(customerRepository.save(c));
    }

    @Override @Transactional
    public void deleteCustomer(Long id) {
        log.info("Deleting customer id={}", id);
        customerRepository.delete(findOrThrow(id));
    }

    @Override
    public PagedResponse<CustomerSummaryResponse> getAllCustomers(Pageable pageable) {
        log.debug("Fetching all customers pageable={}", pageable);
        return toPagedSummary(customerRepository.findAll(pageable));
    }

    @Override
    public PagedResponse<CustomerSummaryResponse> searchCustomers(String search, CustomerStatus status, CustomerTier tier, Pageable pageable) {
        log.debug("Searching customers search={} status={} tier={} pageable={}", search, status, tier, pageable);
        Page<Customer> page = customerRepository.search(search, status, PageRequest.of(0, Integer.MAX_VALUE));
        List<Customer> filtered = page.getContent().stream()
            .filter(customer -> tier == null || dynamicTier(customer) == tier)
            .toList();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        List<Customer> pageContent = start < filtered.size() ? filtered.subList(start, end) : List.of();
        return toPagedSummary(new PageImpl<>(pageContent, pageable, filtered.size()));
    }

    @Override
    public CustomerTier calculateTier(Double annualSpend) {
        log.debug("Calculating tier for annualSpend={}", annualSpend);
        return CustomerTier.fromAnnualSpend(annualSpend);
    }

    public CustomerTier calculateTier(Double annualSpend, java.time.LocalDateTime lastPurchaseAt) {
        log.debug("Calculating tier for annualSpend={} lastPurchaseAt={}", annualSpend, lastPurchaseAt);
        return CustomerTier.fromAnnualSpend(annualSpend, lastPurchaseAt);
    }

    private Customer findOrThrow(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    private CustomerResponse toResponse(Customer c) {
        CustomerResponse response = customerMapper.toResponse(c);
        response.setTier(dynamicTier(c));
        return response;
    }

    private CustomerSummaryResponse toSummary(Customer c) {
        CustomerSummaryResponse summary = customerMapper.toSummary(c);
        summary.setTier(dynamicTier(c));
        return summary;
    }

    private CustomerTier dynamicTier(Customer c) {
        return CustomerTier.fromAnnualSpend(c.getAnnualSpend(), c.getLastPurchaseAt());
    }

    private PagedResponse<CustomerSummaryResponse> toPagedSummary(Page<Customer> page) {
        List<CustomerSummaryResponse> content = page.getContent().stream().map(this::toSummary).toList();
        return PagedResponse.<CustomerSummaryResponse>builder().content(content)
            .pageNumber(page.getNumber()).pageSize(page.getSize())
            .totalElements(page.getTotalElements()).totalPages(page.getTotalPages()).last(page.isLast()).build();
    }
}
