package com.hpote.backend.user.controller;

import com.hpote.backend.common.ApiResponseDto;
import com.hpote.backend.user.dto.OtpVerifyRequest;
import com.hpote.backend.user.dto.RefreshTokenRequest;
import com.hpote.backend.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponseDto<Void>> verifyOtp(
            @Valid @RequestBody OtpVerifyRequest request) {
        userService.verifyPhoneOtp(request.getPhone(), request.getOtp());
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Phone verified successfully", null));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseDto<String>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        String newToken = userService.rotateRefreshToken(request.getRefreshToken());
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Token refreshed", newToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>> logout(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            userService.revokeSession(authentication.getName());
        }
        return ResponseEntity.ok(new ApiResponseDto<>(true, 200, "Logged out successfully", null));
    }
}