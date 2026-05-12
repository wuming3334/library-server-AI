package com.cloudlibrary.service;

import com.cloudlibrary.dto.*;
import com.cloudlibrary.entity.User;
import com.github.pagehelper.PageInfo;

import java.util.Map;

/**
 * 用户服务接口，定义用户相关的业务逻辑方法
 */
public interface UserService {
    /**
     * 用户注册
     * @param dto 注册信息
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录，返回JWT Token和用户信息
     * @param dto 登录信息
     * @return 包含Token和用户信息的Map
     */
    Map<String, Object> login(LoginDTO dto);

    /**
     * 获取当前登录用户的信息
     * @return 用户信息VO
     */
    UserInfoVO currentUserInfo();

    /**
     * 修改当前用户密码
     * @param dto 包含旧密码和新密码的信息
     */
    void changePassword(ChangePasswordDTO dto);

    /**
     * 更新当前用户的个人资料
     * @param dto 更新的资料信息
     * @return 更新后的用户信息
     */
    UserInfoVO updateMe(UpdateProfileDTO dto);

    /**
     * 分页查询用户列表（管理员功能）
     * @param page 页码
     * @param size 每页条数
     * @param keyword 搜索关键词
     * @return 用户分页数据
     */
    PageInfo<UserInfoVO> listUsers(long page, long size, String keyword);

    /**
     * 管理员创建新用户
     * @param dto 用户创建信息
     * @return 新创建的用户信息
     */
    UserInfoVO adminCreateUser(AdminCreateUserDTO dto);

    /**
     * 更新用户状态（启用/禁用）
     * @param id 用户ID
     * @param status 状态值
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 获取当前登录用户对象，不存在则抛出异常
     * @return 当前用户实体
     */
    User currentUserOrThrow();
}

