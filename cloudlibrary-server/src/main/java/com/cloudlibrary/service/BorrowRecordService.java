package com.cloudlibrary.service;

import com.cloudlibrary.dto.BorrowRecordVO;
import com.github.pagehelper.PageInfo;

/**
 * 借阅记录服务接口，定义图书借阅和归还相关的业务逻辑方法
 */
public interface BorrowRecordService {
    /**
     * 借阅图书
     * @param bookId 图书ID
     */
    void borrowBook(Long bookId);

    /**
     * 分页查询当前用户的借阅记录
     * @param page 页码
     * @param size 每页条数
     * @param status 状态筛选
     * @return 借阅记录分页数据
     */
    PageInfo<BorrowRecordVO> pageMyRecords(long page, long size, String status);

    /**
     * 分页查询所有用户的借阅记录（管理员功能）
     * @param page 页码
     * @param size 每页条数
     * @param username 用户名筛选
     * @param status 状态筛选
     * @return 借阅记录分页数据
     */
    PageInfo<BorrowRecordVO> pageAllRecords(long page, long size, String username, String status);

    /**
     * 用户自行归还图书
     * @param recordId 借阅记录ID
     */
    void returnMine(Long recordId);

    /**
     * 管理员强制归还图书
     * @param recordId 借阅记录ID
     */
    void forceReturn(Long recordId);
}

