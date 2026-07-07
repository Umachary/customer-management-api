package com.example.customermanagement.dto;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import lombok.*;
import java.time.LocalDateTime;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Double annualSpend;
    private LocalDateTime lastPurchaseAt;
    private CustomerStatus status;
    private CustomerTier tier;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
