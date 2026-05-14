package com.electroshop.service;

import com.electroshop.dto.request.LoginRequest;
import com.electroshop.dto.request.RefreshTokenRequest;
import com.electroshop.dto.request.RegisterRequest;
import com.electroshop.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);
}
