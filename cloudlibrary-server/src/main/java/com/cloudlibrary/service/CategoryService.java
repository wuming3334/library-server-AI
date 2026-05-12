package com.cloudlibrary.service;

import com.cloudlibrary.dto.CategorySaveDTO;
import com.cloudlibrary.entity.Category;

import java.util.List;

/**
 * 分类服务接口，定义图书分类相关的业务逻辑方法
 */
public interface CategoryService {
    /**
     * 获取所有分类列表
     * @return 分类集合
     */
    List<Category> listAll();

    /**
     * 创建新分类
     * @param dto 分类信息
     * @return 新创建的分类
     */
    Category createCategory(CategorySaveDTO dto);

    /**
     * 更新分类信息
     * @param id 分类ID
     * @param dto 更新的分类信息
     * @return 更新后的分类
     */
    Category updateCategory(Long id, CategorySaveDTO dto);

    /**
     * 删除分类
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}

