package com.example.customermanagement.controller;
import com.example.customermanagement.dto.*;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import com.example.customermanagement.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@Validated
@Tag(name = "Customers", description = "Customer Management API — CRUD, search, and tier calculation")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Tier is automatically calculated from annualSpend.")
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        log.info("Creating customer email={} annualSpend={}", request.getEmail(), request.getAnnualSpend());
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(request));
    }

    @GetMapping
    @Operation(summary = "List all customers (paginated)")
    public ResponseEntity<PagedResponse<CustomerSummaryResponse>> getAllCustomers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        log.debug("Listing customers page={} size={} sort={} direction={}", page, size, sort, direction);
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return ResponseEntity.ok(customerService.getAllCustomers(PageRequest.of(page, size, Sort.by(dir, sort))));
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers by name/email, status, and/or tier")
    public ResponseEntity<PagedResponse<CustomerSummaryResponse>> searchCustomers(
            @Parameter(description = "Free-text on first name, last name, or email")
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) CustomerTier tier,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size) {
        log.debug("Searching customers q={} status={} tier={} page={} size={}", q, status, tier, page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastName", "firstName"));
        return ResponseEntity.ok(customerService.searchCustomers(q, status, tier, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        log.debug("Getting customer by id={}", id);
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @GetMapping("/by-email")
    @Operation(summary = "Get customer by email address")
    public ResponseEntity<CustomerResponse> getCustomerByEmail(@RequestParam String email) {
        log.debug("Getting customer by email={}", email);
        return ResponseEntity.ok(customerService.getCustomerByEmail(email));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a customer (partial); tier recalculated if annualSpend changes")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Long id,
            @Valid @RequestBody UpdateCustomerRequest request) {
        log.info("Updating customer id={} annualSpend={} status={}", id, request.getAnnualSpend(), request.getStatus());
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        log.info("Deleting customer id={}", id);
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tier-preview")
    @Operation(summary = "Preview the tier for a given annual spend and optional last purchase date")
    public ResponseEntity<Map<String, Object>> previewTier(
            @Parameter(description = "Annual spend in USD", required = true) @RequestParam Double annualSpend,
            @Parameter(description = "Most recent purchase timestamp in ISO-8601 format")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime lastPurchaseAt) {
        log.debug("Previewing tier for annualSpend={} lastPurchaseAt={}", annualSpend, lastPurchaseAt);
        CustomerTier tier = customerService.calculateTier(annualSpend, lastPurchaseAt);
        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("annualSpend", annualSpend);
        response.put("lastPurchaseAt", lastPurchaseAt);
        response.put("tier", tier.name());
        response.put("rules", java.util.Map.of(
            "SILVER", "annualSpend < $1,000",
            "GOLD", "annualSpend >= $1,000 and < $10,000 and lastPurchaseAt within 12 months",
            "PLATINUM", "annualSpend >= $10,000 and lastPurchaseAt within 6 months"
        ));
        return ResponseEntity.ok(response);
    }
}
