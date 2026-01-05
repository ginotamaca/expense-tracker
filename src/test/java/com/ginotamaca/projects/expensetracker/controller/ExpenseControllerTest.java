package com.ginotamaca.projects.expensetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import com.ginotamaca.projects.expensetracker.security.JwtAuthenticationFilter;
import com.ginotamaca.projects.expensetracker.security.JwtService;
import com.ginotamaca.projects.expensetracker.security.SecurityConfig;
import com.ginotamaca.projects.expensetracker.service.ExpenseService;
import com.ginotamaca.projects.expensetracker.user.UserContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller layer tests for ExpenseController.
 */
@WebMvcTest(value = ExpenseController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthenticationFilter.class}))
class ExpenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExpenseService expenseService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserContextHolder userContextHolder;

    private CreateExpenseRequest createRequest;
    private ExpenseResponse expenseResponse;

    @BeforeEach
    void setUp() {
        createRequest = CreateExpenseRequest.builder()
                .amount(new BigDecimal("99.99"))
                .currency("USD")
                .category(Category.FOOD)
                .description("Lunch at restaurant")
                .expenseDate(LocalDate.now())
                .paymentMethod("CREDIT_CARD")
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();

        expenseResponse = ExpenseResponse.builder()
                .id(UUID.randomUUID().toString())
                .amount(new BigDecimal("99.99"))
                .currency("USD")
                .category(Category.FOOD)
                .categoryDisplayName("Food & Dining")
                .description("Lunch at restaurant")
                .expenseDate(LocalDate.now())
                .paymentMethod("CREDIT_CARD")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .items(new ArrayList<>())
                .images(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/expenses - Should create expense and return 201")
    @WithMockUser
    void createExpense_Success() throws Exception {
        when(expenseService.createExpense(any(CreateExpenseRequest.class)))
                .thenReturn(expenseResponse);

        mockMvc.perform(post("/api/v1/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(expenseResponse.getId()))
                .andExpect(jsonPath("$.amount").value(99.99))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.categoryDisplayName").value("Food & Dining"));
    }

    @Test
    @DisplayName("POST /api/v1/expenses - Should return 400 for invalid request")
    @WithMockUser
    void createExpense_ValidationError() throws Exception {
        CreateExpenseRequest invalidRequest = CreateExpenseRequest.builder()
                .amount(null) // Required field missing
                .currency("") // Invalid
                .build();

        mockMvc.perform(post("/api/v1/expenses")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/expenses/{id} - Should return expense")
    @WithMockUser
    void getExpenseById_Success() throws Exception {
        when(expenseService.getExpenseById(expenseResponse.getId()))
                .thenReturn(expenseResponse);

        mockMvc.perform(get("/api/v1/expenses/{id}", expenseResponse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expenseResponse.getId()))
                .andExpect(jsonPath("$.amount").value(99.99));
    }

    @Test
    @DisplayName("DELETE /api/v1/expenses/{id} - Should return 204")
    @WithMockUser
    void deleteExpense_Success() throws Exception {
        String expenseId = UUID.randomUUID().toString();

        mockMvc.perform(delete("/api/v1/expenses/{id}", expenseId)
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}

