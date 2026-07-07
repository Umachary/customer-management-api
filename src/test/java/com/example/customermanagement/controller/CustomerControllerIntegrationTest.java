package com.example.customermanagement.controller;
import com.example.customermanagement.dto.CreateCustomerRequest;
import com.example.customermanagement.dto.UpdateCustomerRequest;
import com.example.customermanagement.enums.CustomerStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("CustomerController integration tests")
class CustomerControllerIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test @Order(1) @DisplayName("POST /api/v1/customers — 201 + GOLD tier")
    void createCustomer() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(CreateCustomerRequest.builder()
                .firstName("Test").lastName("User").email("test.it@example.com")
                .phone("555-9999").annualSpend(6000.0).build())))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tier").value("GOLD"))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.id").isNumber());
    }

    @Test @Order(2) @DisplayName("POST /api/v1/customers — 409 for duplicate email")
    void duplicateEmail() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(CreateCustomerRequest.builder()
                .firstName("Dup").lastName("User").email("test.it@example.com").annualSpend(100.0).build())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test @Order(3) @DisplayName("POST /api/v1/customers — 400 for invalid payload")
    void invalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
            .content("{\"firstName\":\"\",\"email\":\"bad\",\"annualSpend\":-1}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test @Order(4) @DisplayName("GET /api/v1/customers — paginated list")
    void listCustomers() throws Exception {
        mockMvc.perform(get("/api/v1/customers").param("page","0").param("size","10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.pageNumber").value(0));
    }

    @Test @Order(5) @DisplayName("GET /api/v1/customers/1 — returns customer detail")
    void getById() throws Exception {
        mockMvc.perform(get("/api/v1/customers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.tier").exists());
    }

    @Test @Order(6) @DisplayName("GET /api/v1/customers/9999 — 404")
    void notFound() throws Exception {
        mockMvc.perform(get("/api/v1/customers/9999")).andExpect(status().isNotFound());
    }

    @Test @Order(7) @DisplayName("GET /tier-preview?annualSpend=30000 — PLATINUM")
    void tierPreview() throws Exception {
        mockMvc.perform(get("/api/v1/customers/tier-preview").param("annualSpend","30000"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.tier").value("PLATINUM"));
    }

    @Test @Order(8) @DisplayName("GET /search?status=ACTIVE — only ACTIVE returned")
    void searchByStatus() throws Exception {
        mockMvc.perform(get("/api/v1/customers/search").param("status","ACTIVE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].status", everyItem(is("ACTIVE"))));
    }

    @Test @Order(9) @DisplayName("PUT /api/v1/customers/1 — recalculates tier to PLATINUM")
    void updateCustomer() throws Exception {
        mockMvc.perform(put("/api/v1/customers/1").contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(UpdateCustomerRequest.builder()
                .annualSpend(30000.0).status(CustomerStatus.ACTIVE).build())))
            .andExpect(status().isOk()).andExpect(jsonPath("$.tier").value("PLATINUM"));
    }

    @Test @Order(10) @DisplayName("DELETE /api/v1/customers/5 — 204")
    void deleteCustomer() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/5")).andExpect(status().isNoContent());
    }

    @Test @Order(11) @DisplayName("DELETE /api/v1/customers/9999 — 404")
    void deleteNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/customers/9999")).andExpect(status().isNotFound());
    }
}
