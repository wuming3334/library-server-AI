package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.BookSaveDTO;
import com.cloudlibrary.entity.Book;
import com.cloudlibrary.service.BookService;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 图书控制器，处理图书的增删改查等操作
 */
@Slf4j
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 分页查询图书列表（支持模糊搜索和分类筛选）
     * @param page 页码
     * @param size 每页条数
     * @param keyword 搜索关键词（书名/作者/出版社）
     * @param categoryId 分类ID
     * @return 图书分页数据
     */
    @GetMapping
    public Result<PageInfo<Book>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId
    ) {
        log.debug("查询图书列表: page={}, size={}, keyword={}, categoryId={}", page, size, keyword, categoryId);
        return Result.success(bookService.pageBooks(page, size, keyword, categoryId));
    }

    /**
     * 获取图书详细信息
     * @param id 图书ID
     * @return 图书详情
     */
    @GetMapping("/{id}")
    public Result<Book> detail(@PathVariable("id") Long id) {
        log.debug("查询图书详情: id={}", id);
        return Result.success(bookService.getBookDetail(id));
    }

    /**
     * 新增图书（仅管理员可用）
     * @param dto 图书信息
     * @return 新增后的图书对象
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Book> create(@Validated @RequestBody BookSaveDTO dto) {
        log.info("新增图书: {}", dto.getName());
        return Result.success(bookService.createBook(dto));
    }

    /**
     * 更新图书信息（仅管理员可用）
     * @param id 图书ID
     * @param dto 更新的图书信息
     * @return 更新后的图书对象
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Result<Book> update(@PathVariable("id") Long id, @Validated @RequestBody BookSaveDTO dto) {
        log.info("更新图书: id={}", id);
        return Result.success(bookService.updateBook(id, dto));
    }

    /**
     * 删除图书（仅管理员可用，逻辑删除）
     * @param id 图书ID
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除图书: id={}", id);
        bookService.deleteBook(id);
        return Result.success(null);
    }

}

