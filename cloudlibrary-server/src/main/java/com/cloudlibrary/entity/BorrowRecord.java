package com.cloudlibrary.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录实体类，用于存储图书借阅信息
 */
@Data
public class BorrowRecord {
    private Long recordId;            // 记录ID
    private Long userId;              // 用户ID
    private Long bookId;              // 图书ID

    private LocalDateTime borrowTime; // 借阅时间
    private LocalDateTime dueTime;    // 应还时间
    private LocalDateTime returnTime; // 实际归还时间

    /**
     * 0借阅中，1已归还（逾期动态判定）
     */
    private String status;

    private Integer deleted;          // 逻辑删除标记（0未删除，1已删除）

    private LocalDateTime createdAt;  // 创建时间
}

