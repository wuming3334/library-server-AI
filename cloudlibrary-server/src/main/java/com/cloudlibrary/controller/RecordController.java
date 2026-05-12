package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.BorrowRecordVO;
import com.cloudlibrary.service.BorrowRecordService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 记录控制器，处理借阅记录的查询和归还操作
 */
@Slf4j
@RestController
@RequestMapping("/api/records")
public class RecordController {

    private final BorrowRecordService borrowRecordService;
    public RecordController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    /**
     * 分页查询当前用户的借阅记录
     * @param page 页码
     * @param size 每页条数
     * @param status 状态筛选（0:借阅中, 1:已归还）
     * @return 借阅记录分页数据
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my")
    public Result<PageInfo<BorrowRecordVO>> my(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String status
    ) {
        log.debug("查询我的借阅记录: page={}, size={}, status={}", page, size, status);
        return Result.success(borrowRecordService.pageMyRecords(page, size, status));
    }

    /**
     * 分页查询所有用户的借阅记录（仅管理员可用）
     * @param page 页码
     * @param size 每页条数
     * @param username 用户名筛选
     * @param status 状态筛选
     * @return 借阅记录分页数据
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public Result<PageInfo<BorrowRecordVO>> all(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status
    ) {
        log.debug("查询所有借阅记录: page={}, size={}, username={}, status={}", page, size, username, status);
        return Result.success(borrowRecordService.pageAllRecords(page, size, username, status));
    }

    /**
     * 用户自行归还图书
     * @param recordId 借阅记录ID
     * @return 操作结果
     */
    @PreAuthorize("hasRole('USER')")
    @PutMapping("/return/{recordId}")
    public Result<Void> returnMine(@PathVariable("recordId") Long recordId) {
        log.info("归还图书: recordId={}", recordId);
        borrowRecordService.returnMine(recordId);
        return Result.success(null);
    }

    /**
     * 管理员强制归还图书
     * @param recordId 借阅记录ID
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/force-return/{recordId}")
    public Result<Void> forceReturn(@PathVariable("recordId") Long recordId) {
        log.info("强制归还: recordId={}", recordId);
        borrowRecordService.forceReturn(recordId);
        return Result.success(null);
    }
}

