package com.ginotamaca.projects.expensetracker.service;

import com.ginotamaca.projects.expensetracker.dto.request.LoginRequest;
import com.ginotamaca.projects.expensetracker.dto.request.RegisterRequest;
import com.ginotamaca.projects.expensetracker.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

}
