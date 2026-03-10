package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpRequest {
    @NotBlank(message = "Email don't be blank")
    private String email;
    @NotBlank(message = "Password don't be blank")
    private String password;
    @NotBlank(message = "OTP don't be blank")
    private String otp;
}
