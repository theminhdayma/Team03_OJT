package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class FormRegister
{
    @NotBlank(message = "lastName don't be blank")
    private String lastName;
    @NotBlank(message = "firstName don't be blank")
    private String firstName;
    @Email(message = "Email does not valid")
    @NotBlank(message = "Email don't be blank")
    private String email;
    @NotBlank(message = "Password don't be blank")
    private String password;

    private LocalDateTime day_verify = null;
}
