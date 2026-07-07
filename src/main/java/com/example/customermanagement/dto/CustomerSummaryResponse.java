package com.example.customermanagement.dto;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerSummaryResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private CustomerStatus status;
    private CustomerTier tier;
}
