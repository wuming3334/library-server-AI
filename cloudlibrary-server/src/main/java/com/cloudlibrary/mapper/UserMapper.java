package com.cloudlibrary.mapper;

import com.cloudlibrary.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    
    @Select("SELECT * FROM user WHERE deleted = 0")
    List<User> selectAll();

    @Select("<script>SELECT * FROM user WHERE deleted = 0" +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if></script>")
    List<User> selectAllWithKeyword(@Param("keyword") String keyword);

    @Select("SELECT * FROM user WHERE user_id = #{id} AND deleted = 0")
    User selectById(@Param("id") Long id);

    @Select("SELECT * FROM user WHERE username = #{username} AND deleted = 0 LIMIT 1")
    User selectByUsername(@Param("username") String username);

    @Insert("INSERT INTO user(username, password, nickname, role, status) VALUES(#{username}, #{password}, #{nickname}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(User user);

    @Update("UPDATE user SET username=#{username}, nickname=#{nickname}, role=#{role}, status=#{status} WHERE user_id=#{userId}")
    int updateById(User user);

    @Delete("UPDATE user SET deleted = 1 WHERE user_id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM user WHERE deleted = 0")
    long count();
}

