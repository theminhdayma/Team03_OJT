package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.*;
import com.ra.base_spring_boot.dto.resp.JwtResponse;
import com.ra.base_spring_boot.model.User;

public interface IAuthService
{

    User register(FormRegister formRegister);
    JwtResponse login(FormLogin formLogin);
    String generateOtp();
    JwtResponse verifyOtpAndLogin(OtpRequest request);
    void forgotPassword(ForgotPasswordRequest request);
    JwtResponse resetPassword(ResetPasswordRequest request);
}
