package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.BorrowRecordVO;
import com.cloudlibrary.service.BorrowRecordService;
import com.github.pagehelper.PageInfo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BorrowController {

    private final BorrowRecordService borrowRecordService;

    public BorrowController(BorrowRecordService borrowRecordService) {
        this.borrowRecordService = borrowRecordService;
    }

    /**
     * 借阅图书（仅普通用户可用）
     * @param bookId 图书ID
     * @return 操作结果
     */
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/borrow/{bookId}")
    public Result<Void> borrow(@PathVariable("bookId") Long bookId) {
        borrowRecordService.borrowBook(bookId);
        return Result.success(null);
    }

    /**
     * 查询我的借阅记录
     * @param page 页码
     * @param size 每页条数
     * @param status 状态筛选
     * @return 借阅记录分页数据
     */
    @GetMapping("/borrow/my")
    public Result<PageInfo<BorrowRecordVO>> myRecords(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String status
    ) {
        return Result.success(borrowRecordService.pageMyRecords(page, size, status));
    }

    /**
     * 查询所有借阅记录（仅管理员可用）
     * @param page 页码
     * @param size 每页条数
     * @param username 用户名筛选
     * @param status 状态筛选
     * @return 借阅记录分页数据
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/borrow/all")
    public Result<PageInfo<BorrowRecordVO>> allRecords(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status
    ) {
        return Result.success(borrowRecordService.pageAllRecords(page, size, username, status));
    }
}

