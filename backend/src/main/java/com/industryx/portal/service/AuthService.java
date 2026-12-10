package com.industryx.portal.service;

import com.industryx.portal.dto.request.LoginRequest;
import com.industryx.portal.dto.request.RegisterRequest;
import com.industryx.portal.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    void forgotPassword(String email);
    void resetPassword(String token, String newPassword);
    void changePassword(String email, String oldPassword, String newPassword);
    void verifyEmail(String token);
}
