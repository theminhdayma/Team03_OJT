package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.UserUpdateDto;
import com.ra.base_spring_boot.dto.resp.UserResponse;
import com.ra.base_spring_boot.dto.resp.UserSearchResponse;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.dto.req.ChangePasswordRequest;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.model.User;
import com.ra.base_spring_boot.model.constants.Status;
import com.ra.base_spring_boot.repository.IUserRepository;
import com.ra.base_spring_boot.security.principle.MyUserDetails;
import com.ra.base_spring_boot.services.CloudinaryService;
import com.ra.base_spring_boot.services.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    @Override
    public Page<User> getUsers(int page, String sort, String dir, UserSearchResponse search) {
        Pageable pageable = PageRequest.of(page - 1, 5,
                Sort.by(dir.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sort));
        if (search != null && search.getMethod() != null && !search.getMethod().trim().isEmpty()) {
            switch (search.getMethod()) {
                case "name":
                    return userRepository.findUsersByNameContainingIgnoreCase(search.getValue(), pageable);
                case "email":
                    return userRepository.findByEmailContainingIgnoreCase(search.getValue(), pageable);
                case "phone":
                    return userRepository.findByPhoneContainingIgnoreCase(search.getValue(), pageable);
                default:
                    break;
            }
        }
        return userRepository.findAllActive(pageable);
    }

    @Override
    public void changeUserStatus(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new HttpNotFound("User not found"));
        if (user.getStatus().equals(Status.ACTIVE)) {
            user.setStatus(Status.BLOCKED);
        }  else {
            user.setStatus(Status.ACTIVE);
        }
        userRepository.save(user);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new HttpNotFound("User not found"));
        return UserResponse.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .build();
    }

    @Override
    public void changePassword(ChangePasswordRequest changePasswordRequest) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = null;
        if (principal instanceof MyUserDetails) {
            user = ((MyUserDetails) principal).getUser();
        } else if (principal instanceof String) {
            user = userRepository.findByEmail((String) principal);
        }
        if (user == null || Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new HttpBadRequest("User not found or deleted");
        }

        if (!passwordEncoder.matches(changePasswordRequest.getCurrentPassword(), user.getPassword())) {
            throw new HttpBadRequest("Old password is incorrect");
        }

        if (!changePasswordRequest.getNewPassword().equals(changePasswordRequest.getConfirmNewPassword())) {
            throw new HttpBadRequest("New password and confirmation do not match");
        }

        if (passwordEncoder.matches(changePasswordRequest.getNewPassword(), user.getPassword())) {
            throw new HttpBadRequest("New password must be different from old password");
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public UserResponse getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        User user = null;

        if (principal instanceof MyUserDetails) {
            user = ((MyUserDetails) principal).getUser();
        } else if (principal instanceof String) {
            user = userRepository.findByEmail((String) principal);
        }

        if (user == null || Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new HttpNotFound("Current user not found or deleted");
        }

        return UserResponse.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    @Transactional
    public UserResponse updateUser(UserUpdateDto dto) throws IOException {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email;
        if (principal instanceof MyUserDetails) {
            email = ((MyUserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            email = (String) principal;
        } else {
            throw new HttpNotFound("User not found");
        }

        User user = userRepository.findByEmail(email);
        if (user == null || Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new HttpNotFound("Current user not found or deleted");
        }

        if (dto.getFirstName() != null && !dto.getFirstName().isEmpty()) {
            user.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null && !dto.getLastName().isEmpty()) {
            user.setLastName(dto.getLastName());
        }
        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getAddress() != null && !dto.getAddress().isEmpty()) {
            user.setAddress(dto.getAddress());
        }
        if (dto.getAvatar() != null && !dto.getAvatar().isEmpty()) {
            String avatarUrl = cloudinaryService.uploadFile(dto.getAvatar());
            user.setAvatar(avatarUrl);
        }

        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        return mapUserToUserResponse(user);
    }

    private UserResponse mapUserToUserResponse(User user) {
        return UserResponse.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    @Transactional
    public void deleteUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.getRoles().clear();
        user.getBookings().clear();

        userRepository.save(user);

        userRepository.delete(user);
    }
}
