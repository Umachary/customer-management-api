package com.example.customermanagement.dto;
import com.example.customermanagement.enums.CustomerStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CreateCustomerRequest {
    @NotBlank(message = "First name is required")
    @Size(max = 100) private String firstName;
    @NotBlank(message = "Last name is required")
    @Size(max = 100) private String lastName;
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255) private String email;
    @Pattern(regexp = "^[\\+\\d\\s\\-\\.\\(\\)]{7,30}$", message = "Phone number is invalid")
    private String phone;
    @NotNull(message = "Annual spend is required")
    @PositiveOrZero(message = "Annual spend must be zero or positive")
    private Double annualSpend;
    @PastOrPresent(message = "Last purchase date cannot be in the future")
    private LocalDateTime lastPurchaseAt;
    private CustomerStatus status;
}
