package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.*;
import com.ra.base_spring_boot.dto.resp.JwtResponse;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Role;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.model.constants.Provider;
import com.ra.base_spring_boot.model.constants.RoleName;
import com.ra.base_spring_boot.model.constants.Status;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.security.jwt.JwtProvider;
import com.ra.base_spring_boot.security.principle.MyUserDetails;
import com.ra.base_spring_boot.services.IAuthService;
import com.ra.base_spring_boot.services.IRoleService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final IRoleService roleService;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final JavaMailSender mailSender;

    @Override
    public User register(FormRegister formRegister) {
        if (userRepository.existsByEmail(formRegister.getEmail())) {
            throw new HttpConflict("Email is already registered");
        }

        Set<Role> roleSet = new HashSet<>();
        roleSet.add(roleService.findByRoleName(RoleName.ROLE_USER));

        User user = User.builder()
                .firstName(formRegister.getFirstName())
                .lastName(formRegister.getLastName())
                .email(formRegister.getEmail())
                .password(passwordEncoder.encode(formRegister.getPassword()))
                .status(Status.ACTIVE)
                .provider(Provider.LOCAL)
                .createdAt(LocalDateTime.now())
                .roles(new ArrayList<>(roleSet))
                .build();

        String otp = generateOtp();
        user.setOtp(otp);
        user.setPoints(0);

        User savedUser = userRepository.save(user);
        sendOtpEmail(savedUser, otp);
        return savedUser;
    }


    @Override
    public JwtResponse login(FormLogin formLogin) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(formLogin.getEmail(), formLogin.getPassword())
            );
        } catch (AuthenticationException e) {
            throw new HttpBadRequest("Email or password is incorrect");
        }

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();

        if (userDetails.getUser().getStatus() == Status.BLOCKED) {
            throw new HttpBadRequest("Account is blocked");
        }

        String token = jwtProvider.generateToken(userDetails.getUsername());

        return JwtResponse.builder()
                .accessToken(token)
                .user(userDetails.getUser())
                .roles(
                        userDetails.getAuthorities()
                                .stream()
                                .map(GrantedAuthority::getAuthority)
                                .collect(Collectors.toList())
                )
                .build();
    }

    @Override
    public String generateOtp() {
        int otp = (int) (100000 + Math.random() * 900000);
        return String.valueOf(otp);
    }

    @Override
    public JwtResponse verifyOtpAndLogin(OtpRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new HttpNotFound("Not found user with email: " + request.getEmail());
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new HttpConflict("Password is incorrect");
        }

        if (!request.getOtp().equals(user.getOtp())) {
            throw new HttpConflict("OTP is incorrect");
        }

        user.setOtp(null);
        user.setDateVerify(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtProvider.generateToken(user.getEmail());

        return JwtResponse.builder()
                .accessToken(token)
                .user(user)
                .roles(user.getRoles()
                        .stream()
                        .map(role -> role.getRoleName().name())
                        .collect(Collectors.toList())
                )
                .build();
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new HttpNotFound("Not found user with email: " + request.getEmail());
        }
        String otp = generateOtp();
        user.setOtp(otp);
        userRepository.save(user);
        sendOtpEmail(user, otp);
    }

    @Override
    public JwtResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail());
        if (user == null) {
            throw new HttpNotFound("Not found user with email: " + request.getEmail());
        }
        if (!request.getOtp().equals(user.getOtp())) {
            throw new HttpBadRequest("OTP is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setOtp(null);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        sendPasswordChangeConfirmationEmail(user);

        String token = jwtProvider.generateToken(user.getEmail());
        return JwtResponse.builder()
                .accessToken(token)
                .user(user)
                .roles(user.getRoles()
                        .stream()
                        .map(role -> role.getRoleName().name())
                        .collect(Collectors.toList())
                )
                .build();
    }

    private void sendOtpEmail(User user, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setSubject("OTP verification");

            String text = "Hello " + user.getFirstName() + " " + user.getLastName() + ",\n\n"
                    + "Your OTP for verification is: " + otp + "\n\n"
                    + "Please use this OTP to complete your registration or password reset.\n\n"
                    + "Thank you for using our system!";

            helper.setText(text, false);

            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    private void sendPasswordChangeConfirmationEmail(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setSubject("Confirmation of Password Change");

            String content = "Hello " + user.getFirstName() + " " + user.getLastName() + ",\n\n"
                    + "Your password has been successfully changed.\n\n"
                    + "If you did not request this change, please contact our support team immediately.\n\n"
                    + "Thank you for using our system!";

            helper.setText(content, false);
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
