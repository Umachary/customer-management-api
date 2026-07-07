package com.example.customermanagement.dto;
import com.example.customermanagement.enums.CustomerStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateCustomerRequest {
    @Size(max = 100) private String firstName;
    @Size(max = 100) private String lastName;
    @Email @Size(max = 255) private String email;
    @Pattern(regexp = "^[\\+\\d\\s\\-\\.\\(\\)]{7,30}$", message = "Phone number is invalid")
    private String phone;
    @PositiveOrZero(message = "Annual spend must be zero or positive")
    private Double annualSpend;
    @PastOrPresent(message = "Last purchase date cannot be in the future")
    private LocalDateTime lastPurchaseAt;
    private CustomerStatus status;
}
