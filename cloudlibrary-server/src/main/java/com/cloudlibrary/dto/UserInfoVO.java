package com.cloudlibrary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserInfoVO {
    private Long userId;
    private String username;
    private String nickname;
    private String role;
    private Integer status;
}

