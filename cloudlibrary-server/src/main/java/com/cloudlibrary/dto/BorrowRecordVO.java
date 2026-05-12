package com.cloudlibrary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class BorrowRecordVO {
    private Long recordId;
    private Long userId;
    private String username;
    private Long bookId;
    private String bookName;
    private LocalDateTime borrowTime;
    private LocalDateTime dueTime;
    private LocalDateTime returnTime;
    /**
     * 0借阅中，1已归还，2逾期（动态判定）
     */
    private String status;
}

