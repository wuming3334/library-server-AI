package com.cloudlibrary.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类，用于存储系统用户信息
 */
@Data
public class User {
    private Long userId;        // 用户ID
    private String username;    // 用户名
    private String password;    // 密码
    private String nickname;    // 昵称
    private String role;        // 角色（如：admin, user）
    private Integer status;     // 状态（0禁用，1启用）
    private Integer deleted;    // 逻辑删除标记（0未删除，1已删除）
    private LocalDateTime createdAt;  // 创建时间
    private LocalDateTime updatedAt;  // 更新时间
}

