package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.ChangePasswordDTO;
import com.cloudlibrary.dto.LoginDTO;
import com.cloudlibrary.dto.RegisterDTO;
import com.cloudlibrary.dto.UserInfoVO;
import com.cloudlibrary.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器，处理用户注册、登录、获取信息和修改密码等认证相关操作
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private  UserService userService;

    /**
     * 用户注册接口
     * @param dto 包含用户名和密码的注册信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        log.info("用户注册: {}", dto.getUsername());
        userService.register(dto);
        return Result.success(null);
    }

    /**
     * 用户登录接口
     * @param dto 包含用户名和密码的登录信息
     * @return JWT Token 及用户基本信息
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO dto) {
        log.info("用户登录: {}", dto.getUsername());
        Map<String, Object> data = userService.login(dto);
        return Result.success(data);
    }

    /**
     * 获取当前登录用户信息
     * @return 当前用户的详细信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        log.debug("获取用户信息");
        return Result.success(userService.currentUserInfo());
    }

    /**
     * 修改当前用户密码
     * @param dto 包含旧密码和新密码的信息
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO dto) {
        log.info("修改密码");
        userService.changePassword(dto);
        return Result.success(null);
    }
}

