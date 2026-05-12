package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.dto.CategorySaveDTO;
import com.cloudlibrary.entity.Category;
import com.cloudlibrary.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器，处理图书分类的增删改查等操作
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private  CategoryService categoryService;

 /*   private final CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }*/

    /**
     * 获取全部分类列表（不分页）
     * @return 分类集合
     */
    @GetMapping
    public Result<List<Category>> listAll() {
        log.debug("查询所有分类");
        return Result.success(categoryService.listAll());
    }

    /**
     * 新增图书分类（仅管理员可用）
     * @param dto 分类名称信息
     * @return 新增的分类对象
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Result<Category> create(@Validated @RequestBody CategorySaveDTO dto) {
        log.info("新增分类: {}", dto.getName());
        return Result.success(categoryService.createCategory(dto));
    }

    /**
     * 更新分类名称（仅管理员可用）
     * @param id 分类ID
     * @param dto 更新的分类信息
     * @return 更新后的分类对象
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Result<Category> update(@PathVariable Long id, @Validated @RequestBody CategorySaveDTO dto) {
        log.info("更新分类: id={}", id);
        return Result.success(categoryService.updateCategory(id, dto));
    }

    /**
     * 删除分类（仅管理员可用，需校验无关联图书）
     * @param id 分类ID
     * @return 操作结果
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        log.info("删除分类: id={}", id);
        categoryService.deleteCategory(id);
        return Result.success(null);
    }
}

