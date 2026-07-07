package com.example.customermanagement.service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.customermanagement.dto.CreateCustomerRequest;
import com.example.customermanagement.dto.CustomerResponse;
import com.example.customermanagement.dto.CustomerSummaryResponse;
import com.example.customermanagement.dto.UpdateCustomerRequest;
import com.example.customermanagement.entity.Customer;
import com.example.customermanagement.enums.CustomerStatus;
import com.example.customermanagement.enums.CustomerTier;
import com.example.customermanagement.exception.CustomerNotFoundException;
import com.example.customermanagement.exception.DuplicateEmailException;
import com.example.customermanagement.mapper.CustomerMapper;
import com.example.customermanagement.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerServiceImpl unit tests")
class CustomerServiceImplTest {
    @Mock CustomerRepository customerRepository;
    @Mock CustomerMapper customerMapper;
    @InjectMocks CustomerServiceImpl customerService;
    private Customer sample;

    @BeforeEach void setUp() {
        sample = Customer.builder().id(1L).firstName("Alice").lastName("Johnson")
            .email("alice@example.com").phone("555-1001").annualSpend(12500.00)
            .lastPurchaseAt(LocalDateTime.now().minusDays(30))
            .status(CustomerStatus.ACTIVE)
            .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();

        when(customerMapper.toEntity(any(CreateCustomerRequest.class))).thenAnswer(invocation -> {
            CreateCustomerRequest request = invocation.getArgument(0);
            return Customer.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .annualSpend(request.getAnnualSpend())
                .lastPurchaseAt(request.getLastPurchaseAt())
                .build();
        });
        when(customerMapper.toResponse(any(Customer.class))).thenAnswer(invocation -> {
            Customer entity = invocation.getArgument(0);
            CustomerResponse response = new CustomerResponse();
            response.setId(entity.getId());
            response.setFirstName(entity.getFirstName());
            response.setLastName(entity.getLastName());
            response.setEmail(entity.getEmail());
            response.setPhone(entity.getPhone());
            response.setAnnualSpend(entity.getAnnualSpend());
            response.setLastPurchaseAt(entity.getLastPurchaseAt());
            response.setStatus(entity.getStatus());
            response.setCreatedAt(entity.getCreatedAt());
            response.setUpdatedAt(entity.getUpdatedAt());
            return response;
        });
        when(customerMapper.toSummary(any(Customer.class))).thenAnswer(invocation -> {
            Customer entity = invocation.getArgument(0);
            CustomerSummaryResponse response = new CustomerSummaryResponse();
            response.setId(entity.getId());
            response.setFirstName(entity.getFirstName());
            response.setLastName(entity.getLastName());
            response.setEmail(entity.getEmail());
            response.setStatus(entity.getStatus());
            return response;
        });
        doAnswer(invocation -> {
            UpdateCustomerRequest request = invocation.getArgument(0);
            Customer entity = invocation.getArgument(1);
            if (request.getFirstName() != null) entity.setFirstName(request.getFirstName());
            if (request.getLastName() != null) entity.setLastName(request.getLastName());
            if (request.getEmail() != null) entity.setEmail(request.getEmail());
            if (request.getPhone() != null) entity.setPhone(request.getPhone());
            if (request.getAnnualSpend() != null) entity.setAnnualSpend(request.getAnnualSpend());
            if (request.getLastPurchaseAt() != null) entity.setLastPurchaseAt(request.getLastPurchaseAt());
            if (request.getStatus() != null) entity.setStatus(request.getStatus());
            return null;
        }).when(customerMapper).updateCustomerFromRequest(any(UpdateCustomerRequest.class), any(Customer.class));
    }

    @Nested @DisplayName("Tier calculation")
    class TierTests {
        @ParameterizedTest(name = "spend={0} => {1}")
        @CsvSource({"0,SILVER","999.99,SILVER","1000,SILVER","4999.99,SILVER",
                    "5000,SILVER","9999.99,SILVER","10000,GOLD","24999.99,GOLD","100000,GOLD"})
        void shouldCalculateTier(double spend, CustomerTier expected) {
            assertThat(customerService.calculateTier(spend)).isEqualTo(expected);
        }

        @Test void shouldCalculateGoldWhenHighSpendAndRecentPurchase() {
            assertThat(customerService.calculateTier(5_000.0, LocalDateTime.now().minusMonths(6))).isEqualTo(CustomerTier.GOLD);
            assertThat(customerService.calculateTier(9_999.99, LocalDateTime.now().minusMonths(11))).isEqualTo(CustomerTier.GOLD);
        }

        @Test void shouldCalculatePlatinumWhenVeryHighSpendAndVeryRecentPurchase() {
            assertThat(customerService.calculateTier(15_000.0, LocalDateTime.now().minusMonths(5))).isEqualTo(CustomerTier.PLATINUM);
        }

        @Test void shouldFallbackToGoldWithoutRecentPurchaseForHighSpend() {
            assertThat(customerService.calculateTier(15_000.0, LocalDateTime.now().minusMonths(7))).isEqualTo(CustomerTier.GOLD);
        }
    }

    @Nested @DisplayName("Create")
    class CreateTests {
        @Test @DisplayName("creates customer with correct GOLD tier for $12,500")
        void createWithGoldTier() {
            CreateCustomerRequest req = CreateCustomerRequest.builder()
                .firstName("Alice").lastName("Johnson").email("alice@example.com")
                .phone("555-1001").annualSpend(12500.00)
                .lastPurchaseAt(LocalDateTime.now().minusDays(30)).build();
            when(customerRepository.existsByEmail("alice@example.com")).thenReturn(false);
            when(customerRepository.save(any())).thenReturn(sample);
            CustomerResponse r = customerService.createCustomer(req);
            assertThat(r.getTier()).isEqualTo(CustomerTier.GOLD);
            assertThat(r.getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        }
        @Test @DisplayName("throws DuplicateEmailException for existing email")
        void throwsOnDuplicate() {
            CreateCustomerRequest req = CreateCustomerRequest.builder()
                .firstName("X").lastName("Y").email("alice@example.com").annualSpend(100.0).build();
            when(customerRepository.existsByEmail("alice@example.com")).thenReturn(true);
            assertThatThrownBy(() -> customerService.createCustomer(req))
                .isInstanceOf(DuplicateEmailException.class).hasMessageContaining("alice@example.com");
            verify(customerRepository, never()).save(any());
        }
        @Test @DisplayName("defaults status to ACTIVE")
        void defaultsToActive() {
            Customer c = Customer.builder().id(2L).firstName("New").lastName("User")
                .email("new@example.com").annualSpend(500.0).status(CustomerStatus.ACTIVE)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
            when(customerRepository.existsByEmail(any())).thenReturn(false);
            when(customerRepository.save(any())).thenReturn(c);
            assertThat(customerService.createCustomer(CreateCustomerRequest.builder()
                .firstName("New").lastName("User").email("new@example.com").annualSpend(500.0).build())
                .getStatus()).isEqualTo(CustomerStatus.ACTIVE);
        }
    }

    @Nested @DisplayName("Read")
    class ReadTests {
        @Test void getById() {
            when(customerRepository.findById(1L)).thenReturn(Optional.of(sample));
            assertThat(customerService.getCustomerById(1L).getEmail()).isEqualTo("alice@example.com");
            assertThat(customerService.getCustomerById(1L).getTier()).isEqualTo(CustomerTier.PLATINUM);
        }
        @Test void throwsWhenNotFound() {
            when(customerRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> customerService.getCustomerById(99L)).isInstanceOf(CustomerNotFoundException.class);
        }
        @Test void getByEmail() {
            when(customerRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(sample));
            assertThat(customerService.getCustomerByEmail("alice@example.com").getFirstName()).isEqualTo("Alice");
        }
        @Test void throwsWhenEmailNotFound() {
            when(customerRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());
            assertThatThrownBy(() -> customerService.getCustomerByEmail("x@x.com")).isInstanceOf(CustomerNotFoundException.class);
        }
    }

    @Nested @DisplayName("Search")
    class SearchTests {
        @Test void filtersSearchResultsByCalculatedTier() {
            Customer silverCustomer = Customer.builder().id(2L).firstName("Bob").lastName("Smith")
                .email("bob@example.com").annualSpend(500.0).status(CustomerStatus.ACTIVE)
                .lastPurchaseAt(null).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
            when(customerRepository.search("", null, any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(silverCustomer), PageRequest.of(0, 20), 1));

            var result = customerService.searchCustomers("", null, CustomerTier.GOLD, PageRequest.of(0, 20));

            assertThat(result.getContent()).isEmpty();
        }
    }

    @Nested @DisplayName("Update")
    class UpdateTests {
        @Test @DisplayName("recalculates tier to PLATINUM on spend update")
        void recalculatesTier() {
            Customer plat = Customer.builder().id(1L).firstName("Alice").lastName("Johnson")
                .email("alice@example.com").annualSpend(30000.0).status(CustomerStatus.ACTIVE)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
            when(customerRepository.findById(1L)).thenReturn(Optional.of(sample));
            when(customerRepository.save(any())).thenReturn(plat);
            assertThat(customerService.updateCustomer(1L, UpdateCustomerRequest.builder().annualSpend(30000.0).build())
                .getTier()).isEqualTo(CustomerTier.PLATINUM);
        }
        @Test @DisplayName("throws DuplicateEmailException when email belongs to another customer")
        void throwsOnEmailConflict() {
            when(customerRepository.findById(1L)).thenReturn(Optional.of(sample));
            when(customerRepository.existsByEmailAndIdNot("taken@x.com", 1L)).thenReturn(true);
            assertThatThrownBy(() -> customerService.updateCustomer(1L, UpdateCustomerRequest.builder().email("taken@x.com").build()))
                .isInstanceOf(DuplicateEmailException.class);
        }
        @Test @DisplayName("throws CustomerNotFoundException for unknown id")
        void throwsWhenNotFound() {
            when(customerRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> customerService.updateCustomer(99L, new UpdateCustomerRequest()))
                .isInstanceOf(CustomerNotFoundException.class);
        }
    }

    @Nested @DisplayName("Delete")
    class DeleteTests {
        @Test void deletesSuccessfully() {
            when(customerRepository.findById(1L)).thenReturn(Optional.of(sample));
            assertThatCode(() -> customerService.deleteCustomer(1L)).doesNotThrowAnyException();
            verify(customerRepository).delete(sample);
        }
        @Test void throwsWhenNotFound() {
            when(customerRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> customerService.deleteCustomer(99L)).isInstanceOf(CustomerNotFoundException.class);
        }
    }
}
