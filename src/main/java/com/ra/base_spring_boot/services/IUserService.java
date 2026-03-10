package com.ra.base_spring_boot.services;

import com.ra.base_spring_boot.dto.req.UserUpdateDto;
import com.ra.base_spring_boot.dto.resp.UserResponse;
import com.ra.base_spring_boot.dto.resp.UserSearchResponse;
import com.ra.base_spring_boot.model.User;
import org.springframework.data.domain.Page;
import com.ra.base_spring_boot.dto.req.ChangePasswordRequest;

import java.io.IOException;

public interface IUserService {
    void changePassword(ChangePasswordRequest changePasswordRequest);
    Page<User> getUsers(int page, String sort, String dir, UserSearchResponse search);
    void changeUserStatus(Long id);
    UserResponse getUserById(Long id);
    UserResponse getCurrentUser();
    UserResponse updateUser(UserUpdateDto dto) throws IOException;
    void deleteUserById(Long userId);
}
