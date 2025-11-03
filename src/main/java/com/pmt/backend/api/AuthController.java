package com.pmt.backend.api;

import com.pmt.backend.model.dto.AuthResponse;
import com.pmt.backend.model.dto.LoginRequest;
import com.pmt.backend.model.dto.RegisterRequest;
import com.pmt.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }
}
