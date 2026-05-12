package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.ChangePasswordDTO;
import com.cloudlibrary.dto.LoginDTO;
import com.cloudlibrary.dto.RegisterDTO;
import com.cloudlibrary.dto.UserInfoVO;
import com.cloudlibrary.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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
        Map<String, Object> data = userService.login(dto);
        return Result.success(data);
    }

    /**
     * 获取当前登录用户信息
     * @return 当前用户的详细信息
     */
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        return Result.success(userService.currentUserInfo());
    }

    /**
     * 修改当前用户密码
     * @param dto 包含旧密码和新密码的信息
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(dto);
        return Result.success(null);
    }
}

