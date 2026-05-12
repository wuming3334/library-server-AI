package com.cloudlibrary.service.impl;

import com.cloudlibrary.common.BusinessException;
import com.cloudlibrary.dto.CategorySaveDTO;
import com.cloudlibrary.entity.Book;
import com.cloudlibrary.entity.Category;
import com.cloudlibrary.mapper.BookMapper;
import com.cloudlibrary.mapper.CategoryMapper;
import com.cloudlibrary.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final BookMapper bookMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, BookMapper bookMapper) {
        this.categoryMapper = categoryMapper;
        this.bookMapper = bookMapper;
    }

    @Override
    public List<Category> listAll() {
        return categoryMapper.selectAll();
    }

    @Override
    public Category createCategory(CategorySaveDTO dto) {
        List<Category> all = categoryMapper.selectAll();
        boolean exists = all.stream().anyMatch(c -> c.getName().equals(dto.getName()));
        if (exists) throw new BusinessException("分类已存在");
        Category c = new Category();
        c.setName(dto.getName());
        categoryMapper.insert(c);
        return c;
    }

    @Override
    public Category updateCategory(Long id, CategorySaveDTO dto) {
        Category c = categoryMapper.selectById(id);
        if (c == null) throw new BusinessException("分类不存在");
        c.setName(dto.getName());
        categoryMapper.updateById(c);
        return c;
    }

    @Override
    public void deleteCategory(Long id) {
        List<Book> books = bookMapper.selectAll();
        long count = books.stream().filter(b -> b.getCategoryId() != null && b.getCategoryId().equals(id)).count();
        if (count > 0) throw new BusinessException("该分类下存在图书，无法删除");
        categoryMapper.deleteById(id);
    }
}

