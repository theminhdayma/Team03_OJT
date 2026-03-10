package com.ra.base_spring_boot.dto.req;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class FormLogin
{
    @NotBlank(message = "Email don't be blank")
    @Email(message = "Email does not valid")
    private String email;
    @NotBlank(message = "Password don't be blank")
    private String password;
}
