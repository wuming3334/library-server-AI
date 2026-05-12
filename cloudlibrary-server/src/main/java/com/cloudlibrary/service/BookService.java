package com.cloudlibrary.service;

import com.cloudlibrary.dto.BookSaveDTO;
import com.cloudlibrary.entity.Book;
import com.github.pagehelper.PageInfo;

/**
 * 图书服务接口，定义图书相关的业务逻辑方法
 */
public interface BookService {
    /**
     * 分页查询图书列表
     * @param page 页码
     * @param size 每页条数
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @return 图书分页数据
     */
    PageInfo<Book> pageBooks(long page, long size, String keyword, Long categoryId);

    /**
     * 获取图书详细信息
     * @param id 图书ID
     * @return 图书详情
     */
    Book getBookDetail(Long id);

    /**
     * 创建新图书
     * @param dto 图书信息
     * @return 新创建的图书
     */
    Book createBook(BookSaveDTO dto);

    /**
     * 更新图书信息
     * @param id 图书ID
     * @param dto 更新的图书信息
     * @return 更新后的图书
     */
    Book updateBook(Long id, BookSaveDTO dto);

    /**
     * 删除图书（逻辑删除）
     * @param id 图书ID
     */
    void deleteBook(Long id);
}

