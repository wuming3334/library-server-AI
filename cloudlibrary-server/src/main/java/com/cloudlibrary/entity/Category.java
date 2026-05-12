package com.cloudlibrary.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图书分类实体类，用于存储图书分类信息
 */
@Data
public class Category {
    private Long categoryId;          // 分类ID
    private String name;              // 分类名称
    private Integer deleted;          // 逻辑删除标记（0未删除，1已删除）
    private LocalDateTime createdAt;  // 创建时间
    private LocalDateTime updatedAt;  // 更新时间
}

