package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @Email(message = "Email does not valid")
    @NotBlank(message = "Email don't be blank")
    private String email;

    @NotBlank(message = "OTP don't be blank")
    private String otp;

    @NotBlank(message = "newPassword don't be blank")
    private String newPassword;
}
