package com.cloudlibrary.service.impl;

import com.cloudlibrary.common.BusinessException;
import com.cloudlibrary.dto.BookSaveDTO;
import com.cloudlibrary.entity.Book;
import com.cloudlibrary.mapper.BookMapper;
import com.cloudlibrary.service.BookService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;

    public BookServiceImpl(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    @Override
    public com.github.pagehelper.PageInfo<Book> pageBooks(long page, long size, String keyword, Long categoryId) {
        // 开启分页
        com.github.pagehelper.PageHelper.startPage((int) page, (int) size);
        List<Book> all = bookMapper.selectAll();
        
        // 简单过滤（生产环境建议在 Mapper XML 中写动态 SQL）
        List<Book> filtered = all.stream()
                .filter(b -> (keyword == null || b.getName().contains(keyword) || b.getAuthor().contains(keyword)) 
                          && (categoryId == null || b.getCategoryId().equals(categoryId)))
                .collect(Collectors.toList());

        return new com.github.pagehelper.PageInfo<>(filtered);
    }

    @Override
    public Book getBookDetail(Long id) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw new BusinessException("图书不存在");
        return b;
    }

    @Override
    public Book createBook(BookSaveDTO dto) {
        Book b = new Book();
        copy(dto, b);
        if (b.getStock() == null) b.setStock(1);
        if (b.getAvailableStock() == null) b.setAvailableStock(1);
        bookMapper.insert(b);
        return b;
    }

    @Override
    public Book updateBook(Long id, BookSaveDTO dto) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw new BusinessException("图书不存在");
        copy(dto, b);
        bookMapper.updateById(b);
        return b;
    }

    @Override
    public void deleteBook(Long id) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw new BusinessException("图书不存在");
        if ("1".equals(b.getStatus())) throw new BusinessException("借阅中不可删除");
        bookMapper.deleteById(id);
    }

    private void copy(BookSaveDTO dto, Book b) {
        b.setName(dto.getName());
        b.setAuthor(dto.getAuthor());
        b.setPublisher(dto.getPublisher());
        b.setIsbn(dto.getIsbn());
        b.setCategoryId(dto.getCategoryId());
        b.setPrice(dto.getPrice());
        b.setDescription(dto.getDescription());
        b.setCoverUrl(dto.getCoverUrl());
        b.setStatus(dto.getStatus());
        b.setStock(dto.getStock());
        b.setAvailableStock(dto.getAvailableStock());
        b.setIsRecommend(dto.getIsRecommend() == null ? 0 : dto.getIsRecommend());
    }
}

