package com.ra.base_spring_boot.controller;

import com.ra.base_spring_boot.dto.ResponseWrapper;
import com.ra.base_spring_boot.dto.req.ChangePasswordRequest;
import com.ra.base_spring_boot.dto.req.UserUpdateDto;
import com.ra.base_spring_boot.dto.resp.UserResponse;
import com.ra.base_spring_boot.dto.resp.UserSearchResponse;
import com.ra.base_spring_boot.services.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/users")
public class UserController {

    private final IUserService userService;

    @GetMapping
    public ResponseEntity<?> getUsers(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "id") String sort,
                                      @RequestParam(defaultValue = "asc") String dir,
                                      @Valid @ModelAttribute UserSearchResponse search) {
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(userService.getUsers(page, sort, dir, search))
                        .message("List of users")
                        .build()
        );
    }

    @PutMapping("/{id}/lock")
    public ResponseEntity<?> lock(@PathVariable Long id) {
        userService.changeUserStatus(id);
        UserResponse userDTO = userService.getUserById(id);
        return ResponseEntity.ok().body(
                ResponseWrapper.builder()
                        .code(200)
                        .status(HttpStatus.OK)
                        .data(userDTO)
                        .message("User status changed successfully")
                        .build()
        );
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ResponseEntity.ok(
                ResponseWrapper.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .message("Password changed successfully!")
                        .build()
        );
    }

    @GetMapping("/me")
    public ResponseEntity<ResponseWrapper<UserResponse>> getCurrentUser() {
        UserResponse userDTO = userService.getCurrentUser();
        ResponseWrapper<UserResponse> response = ResponseWrapper.<UserResponse>builder()
                .status(HttpStatus.OK)
                .code(HttpStatus.OK.value())
                .data(userDTO)
                .message("Get current user successfully")
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me")
    public ResponseEntity<ResponseWrapper<UserResponse>> patchCurrentUser(@Valid @ModelAttribute UserUpdateDto userUpdateDto) throws IOException {
        UserResponse updatedUser = userService.updateUser(userUpdateDto);
        return ResponseEntity.ok(
                ResponseWrapper.<UserResponse>builder()
                        .status(HttpStatus.OK)
                        .code(HttpStatus.OK.value())
                        .data(updatedUser)
                        .message("Update current user successfully")
                        .build()
        );
    }

}
