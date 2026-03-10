package com.ra.base_spring_boot.dto.resp;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserStatusResponse {
    private String status;
    private Long totalUsers;
    private List<String> emails;
}
