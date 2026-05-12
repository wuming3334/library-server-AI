package com.cloudlibrary.service.impl;

import com.cloudlibrary.common.BusinessException;
import com.cloudlibrary.dto.BookSaveDTO;
import com.cloudlibrary.entity.Book;
import com.cloudlibrary.mapper.BookMapper;
import com.cloudlibrary.service.BookService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BookServiceImpl implements BookService {

    private final BookMapper bookMapper;

    public BookServiceImpl(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    @Override
    public PageInfo<Book> pageBooks(long page, long size, String keyword, Long categoryId) {
        // 开启分页
        PageHelper.startPage((int) page, (int) size);
        
        // 使用Mapper的条件查询，让数据库层面完成过滤和分页
        List<Book> filtered = bookMapper.selectByCondition(keyword, categoryId);

        // 动态计算状态和库存
        filtered.forEach(book -> {
            int stock = book.getStock() == null ? 0 : book.getStock();
            int borrowed = book.getBorrowedCount() == null ? 0 : book.getBorrowedCount();
            int available = stock - borrowed;
            
            book.setAvailableStock(available);
            // 动态判定状态：如果库存为0或已全部借出，则标记为不可借
            if (available <= 0) {
                book.setStatus("2"); // 无货/下架
            } else {
                book.setStatus("0"); // 可借
            }
        });

        return new PageInfo<>(filtered);
    }

    @Override
    @Cacheable(value = "book", key = "#id")
    public Book getBookDetail(Long id) {
        log.debug("从数据库查询图书详情: {}", id);
        Book b = bookMapper.selectById(id);
        if (b == null) throw new BusinessException("图书不存在");
        return b;
    }

    @Override
    @CacheEvict(value = "book", allEntries = true)
    public Book createBook(BookSaveDTO dto) {
        Book b = new Book();
        copy(dto, b);
        if (b.getStock() == null) b.setStock(1);
        if (b.getAvailableStock() == null) b.setAvailableStock(1);
        bookMapper.insert(b);
        return b;
    }

    @Override
    @CacheEvict(value = "book", key = "#id")
    public Book updateBook(Long id, BookSaveDTO dto) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw new BusinessException("图书不存在");
        copy(dto, b);
        bookMapper.updateById(b);
        return b;
    }

    @Override
    @CacheEvict(value = "book", key = "#id")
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

