package com.cloudlibrary.service.impl;

import com.cloudlibrary.common.BusinessException;
import com.cloudlibrary.common.SecurityUtils;
import com.cloudlibrary.dto.*;
import com.cloudlibrary.entity.User;
import com.cloudlibrary.mapper.UserMapper;
import com.cloudlibrary.security.JwtTokenProvider;
import com.cloudlibrary.service.UserService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_INIT_PASSWORD = "123456";
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void register(RegisterDTO dto) {
        User existing = userMapper.selectByUsername(dto.getUsername());
        if (existing != null) throw new BusinessException("用户名已存在");

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole("USER");
        user.setStatus(0);
        userMapper.insert(user);
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null || user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", new UserInfoVO(user.getUserId(), user.getUsername(), user.getNickname(), user.getRole(), user.getStatus()));
        return data;
    }

    @Override
    public UserInfoVO currentUserInfo() {
        User user = currentUserOrThrow();
        return new UserInfoVO(user.getUserId(), user.getUsername(), user.getNickname(), user.getRole(), user.getStatus());
    }

    @Override
    public void changePassword(ChangePasswordDTO dto) {
        User user = currentUserOrThrow();
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public UserInfoVO updateMe(UpdateProfileDTO dto) {
        User user = currentUserOrThrow();
        user.setNickname(dto.getNickname());
        userMapper.updateById(user);
        return new UserInfoVO(user.getUserId(), user.getUsername(), user.getNickname(), user.getRole(), user.getStatus());
    }

    @Override
    public com.github.pagehelper.PageInfo<UserInfoVO> listUsers(long page, long size, String keyword) {
        // 开启分页
        com.github.pagehelper.PageHelper.startPage((int) page, (int) size);
        List<User> users = userMapper.selectAllWithKeyword(keyword);
        
        // 转换为 VO
        List<UserInfoVO> vos = users.stream()
                .map(u -> new UserInfoVO(u.getUserId(), u.getUsername(), u.getNickname(), u.getRole(), u.getStatus()))
                .collect(Collectors.toList());

        return new com.github.pagehelper.PageInfo<>(vos);
    }

    @Override
    public UserInfoVO adminCreateUser(AdminCreateUserDTO dto) {
        User existing = userMapper.selectByUsername(dto.getUsername());
        if (existing != null) throw new BusinessException("用户名已存在");

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setRole("USER");
        user.setStatus(0);
        user.setPassword(passwordEncoder.encode(DEFAULT_INIT_PASSWORD));
        userMapper.insert(user);
        return new UserInfoVO(user.getUserId(), user.getUsername(), user.getNickname(), user.getRole(), user.getStatus());
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        if ("ADMIN".equals(user.getRole())) throw new BusinessException("不允许禁用管理员账号");
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public User currentUserOrThrow() {
        String username = SecurityUtils.currentUsername();
        if (username == null) throw new BusinessException("未登录");
        User user = userMapper.selectByUsername(username);
        if (user == null) throw new BusinessException("未登录");
        return user;
    }
}

