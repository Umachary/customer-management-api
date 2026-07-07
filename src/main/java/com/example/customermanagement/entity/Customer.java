package com.example.customermanagement.entity;
import com.example.customermanagement.enums.CustomerStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers", uniqueConstraints = {
    @UniqueConstraint(name = "uk_customer_email", columnNames = "email")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "first_name", nullable = false, length = 100) private String firstName;
    @Column(name = "last_name",  nullable = false, length = 100) private String lastName;
    @Column(name = "email",      nullable = false, length = 255) private String email;
    @Column(name = "phone",      length = 30) private String phone;
    @Column(name = "annual_spend", nullable = false) private Double annualSpend;
    @Column(name = "last_purchase_at") private LocalDateTime lastPurchaseAt;
    @Enumerated(EnumType.STRING) @Column(name = "status", nullable = false, length = 20) private CustomerStatus status;
    @CreationTimestamp @Column(name = "created_at", updatable = false) private LocalDateTime createdAt;
    @UpdateTimestamp   @Column(name = "updated_at") private LocalDateTime updatedAt;
    @PrePersist @PreUpdate
    public void ensureDefaults() {
        if (this.status == null) this.status = CustomerStatus.ACTIVE;
    }
}
