package com.pmt.backend.service;

import com.pmt.backend.model.dto.AuthResponse;
import com.pmt.backend.model.dto.LoginRequest;
import com.pmt.backend.model.dto.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
