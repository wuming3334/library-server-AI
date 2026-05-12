package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.AdminCreateUserDTO;
import com.cloudlibrary.dto.UpdateProfileDTO;
import com.cloudlibrary.dto.UserInfoVO;
import com.cloudlibrary.service.UserService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器，处理用户资料管理、用户列表查询和状态管理等操作
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 修改当前登录用户的个人资料（昵称）
     * @param dto 包含昵称的更新信息
     * @return 更新后的用户信息
     */
    @PutMapping("/me")
    public Result<UserInfoVO> updateMe(@Validated @RequestBody UpdateProfileDTO dto) {
        log.info("更新个人资料");
        return Result.success(userService.updateMe(dto));
    }

    /**
     * 分页查询用户列表（仅管理员可用）
     * @param page 页码
     * @param size 每页条数
     * @param keyword 用户名关键词
     * @return 用户分页数据
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<PageInfo<UserInfoVO>> listUsers(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword
    ) {
        log.debug("查询用户列表: page={}, size={}, keyword={}", page, size, keyword);
        return Result.success(userService.listUsers(page, size, keyword));
    }

    /**
     * 管理员新增普通用户（仅管理员可用）
     * @param dto 用户创建信息
     * @return 新增的用户信息
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<UserInfoVO> adminCreateUser(@Validated @RequestBody AdminCreateUserDTO dto) {
        log.info("管理员创建用户: {}", dto.getUsername());
        return Result.success(userService.adminCreateUser(dto));
    }

    /**
     * 禁用或启用用户账号（仅管理员可用）
     * @param id 用户ID
     * @param status 状态（0:正常, 1:禁用）
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable("id") Long id, @RequestParam("status") Integer status) {
        log.info("更新用户状态: id={}, status={}", id, status);
        userService.updateUserStatus(id, status);
        return Result.success(null);
    }
}

