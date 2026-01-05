package com.ginotamaca.projects.expensetracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ginotamaca.projects.expensetracker.domain.enums.Category;
import com.ginotamaca.projects.expensetracker.dto.request.CreateExpenseRequest;
import com.ginotamaca.projects.expensetracker.dto.request.RegisterRequest;
import com.ginotamaca.projects.expensetracker.dto.response.AuthResponse;
import com.ginotamaca.projects.expensetracker.dto.response.ExpenseResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserIsolationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void userB_cannotAccess_userA_expense() throws Exception {
        // Register User A
        RegisterRequest registerA = RegisterRequest.builder()
                .username("userA")
                .email("userA@test.com")
                .password("password123")
                .build();

        MvcResult registerResultA = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerA)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authA = objectMapper.readValue(
                registerResultA.getResponse().getContentAsString(), AuthResponse.class);

        // User A creates an expense
        CreateExpenseRequest expenseRequest = CreateExpenseRequest.builder()
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .category(Category.FOOD)
                .description("User A's expense")
                .expenseDate(LocalDate.now())
                .paymentMethod("CASH")
                .build();

        MvcResult expenseResult = mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", "Bearer " + authA.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(expenseRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ExpenseResponse expense = objectMapper.readValue(
                expenseResult.getResponse().getContentAsString(), ExpenseResponse.class);

        // Register User B
        RegisterRequest registerB = RegisterRequest.builder()
                .username("userB")
                .email("userB@test.com")
                .password("password123")
                .build();

        MvcResult registerResultB = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerB)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authB = objectMapper.readValue(
                registerResultB.getResponse().getContentAsString(), AuthResponse.class);

        // User B tries to access User A's expense - should get 404
        mockMvc.perform(get("/api/v1/expenses/" + expense.getId())
                        .header("Authorization", "Bearer " + authB.getToken()))
                .andExpect(status().isNotFound());

        // User A can access their own expense
        mockMvc.perform(get("/api/v1/expenses/" + expense.getId())
                        .header("Authorization", "Bearer " + authA.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expense.getId()));
    }
}

