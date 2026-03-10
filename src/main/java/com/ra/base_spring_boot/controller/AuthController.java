package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.*;
import com.ra.base_spring_boot.dto.resp.JwtResponse;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.services.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ResponseWrapper<User>> handleRegister(
            @Valid @RequestBody FormRegister formRegister
    ) {
        User user = authService.register(formRegister);
        return ResponseEntity.created(URI.create("/api/v1/auth/register"))
                .body(ResponseWrapper.<User>builder()
                        .code(HttpStatus.CREATED.value())
                        .status(HttpStatus.CREATED)
                        .data(user)
                        .message("Registration successful")
                        .build());
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ResponseWrapper<JwtResponse>> verifyOtp(
            @Valid @RequestBody OtpRequest request
    ) {
        JwtResponse jwtResponse = authService.verifyOtpAndLogin(request);
        return ResponseEntity.ok(
                ResponseWrapper.<JwtResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(jwtResponse)
                        .message("OTP verified and login successfully")
                        .build()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseWrapper<JwtResponse>> handleLogin(
            @Valid @RequestBody FormLogin formLogin
    ) {
        JwtResponse jwtResponse = authService.login(formLogin);
        return ResponseEntity.ok(
                ResponseWrapper.<JwtResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(jwtResponse)
                        .message("Login successful")
                        .build()
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ResponseWrapper<String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(
                ResponseWrapper.<String>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .message("OTP to reset password has been sent to your email")
                        .build()
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ResponseWrapper<String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request);
        return ResponseEntity.ok(
                ResponseWrapper.<String>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .message("Password has been reset successfully")
                        .build()
        );
    }
}
