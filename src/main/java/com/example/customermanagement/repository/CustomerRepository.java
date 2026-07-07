package com.example.customermanagement.repository;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.customermanagement.entity.Customer;
import com.example.customermanagement.enums.CustomerStatus;
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    Page<Customer> findByStatus(CustomerStatus status, Pageable pageable);
    @Query("""
        SELECT c FROM Customer c
        WHERE (:search IS NULL OR
               LOWER(c.firstName) LIKE LOWER(CONCAT('%',:search,'%')) OR
               LOWER(c.lastName)  LIKE LOWER(CONCAT('%',:search,'%')) OR
               LOWER(c.email)     LIKE LOWER(CONCAT('%',:search,'%')))
        AND (:status IS NULL OR c.status = :status)
        """)
    Page<Customer> search(@Param("search") String search,
                          @Param("status") CustomerStatus status,
                          Pageable pageable);
    long countByStatus(CustomerStatus status);
}
