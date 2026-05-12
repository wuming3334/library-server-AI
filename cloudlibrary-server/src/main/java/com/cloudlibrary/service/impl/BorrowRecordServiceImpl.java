package com.cloudlibrary.service.impl;

import com.cloudlibrary.common.BusinessException;
import com.cloudlibrary.common.SecurityUtils;
import com.cloudlibrary.dto.BorrowRecordVO;
import com.cloudlibrary.entity.Book;
import com.cloudlibrary.entity.BorrowRecord;
import com.cloudlibrary.entity.User;
import com.cloudlibrary.mapper.BookMapper;
import com.cloudlibrary.mapper.BorrowRecordMapper;
import com.cloudlibrary.mapper.UserMapper;
import com.cloudlibrary.service.BorrowRecordService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    private final BorrowRecordMapper recordMapper;
    private final UserMapper userMapper;
    private final BookMapper bookMapper;

    public BorrowRecordServiceImpl(BorrowRecordMapper recordMapper, UserMapper userMapper, BookMapper bookMapper) {
        this.recordMapper = recordMapper;
        this.userMapper = userMapper;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional
    public void borrowBook(Long bookId) {
        String username = SecurityUtils.currentUsername();
        User user = userMapper.selectByUsername(username);
        if (user == null || (user.getStatus() != null && user.getStatus() == 1)) throw new BusinessException("账号异常");

        Book book = bookMapper.selectById(bookId);
        if (book == null) throw new BusinessException("图书不存在");
        if (book.getAvailableStock() == null || book.getAvailableStock() <= 0) throw new BusinessException("当前图书不可借");

        LocalDateTime now = LocalDateTime.now();
        List<BorrowRecord> activeRecords = recordMapper.selectAll().stream()
                .filter(r -> r.getUserId().equals(user.getUserId()) && "0".equals(r.getStatus()) && r.getReturnTime() == null)
                .collect(Collectors.toList());
        
        if (activeRecords.size() >= 3) throw new BusinessException("借阅数量已达上限，请先归还后再借阅");

        long overdueCount = activeRecords.stream().filter(r -> r.getDueTime().isBefore(now)).count();
        if (overdueCount > 0) throw new BusinessException("您有逾期图书未归还，暂时无法借阅");

        // 使用乐观锁扣减库存
        int affectedRows = bookMapper.decreaseAvailableStock(bookId);
        if (affectedRows <= 0) {
            throw new BusinessException("库存不足，借阅失败");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(user.getUserId());
        record.setBookId(bookId);
        record.setBorrowTime(now);
        record.setDueTime(now.plusDays(30));
        record.setStatus("0");
        recordMapper.insert(record);

        // 更新图书状态
        if (book.getAvailableStock() - 1 == 0) {
            book.setStatus("1");
            bookMapper.updateById(book);
        }
    }

    /**
     * 借阅记录
     * @param page
     * @param size
     * @param status
     * @return
     */

    @Override
    public PageInfo<BorrowRecordVO> pageMyRecords(long page, long size, String status) {
        String username = com.cloudlibrary.common.SecurityUtils.currentUsername();
        User user = userMapper.selectByUsername(username);
        
        // 开启分页
        PageHelper.startPage((int) page, (int) size);
        List<BorrowRecord> records = recordMapper.selectAll().stream()
                .filter(r -> r.getUserId().equals(user.getUserId()))
                .filter(r -> status == null || r.getStatus().equals(status))
                .sorted((r1, r2) -> Long.compare(r2.getRecordId(), r1.getRecordId()))
                .collect(Collectors.toList());
        
        return toVoPage(records);
    }

    @Override
    public PageInfo<BorrowRecordVO> pageAllRecords(long page, long size, String username, String status) {
        // 开启分页
        PageHelper.startPage((int) page, (int) size);
        List<BorrowRecord> all = recordMapper.selectAll();
        
        if (username != null && !username.isBlank()) {
            User u = userMapper.selectByUsername(username);
            if (u != null) {
                all = all.stream().filter(r -> r.getUserId().equals(u.getUserId())).collect(Collectors.toList());
            } else {
                all = List.of();
            }
        }
        if (status != null && !status.isBlank()) {
            all = all.stream().filter(r -> r.getStatus().equals(status)).collect(Collectors.toList());
        }
        return toVoPage(all);
    }

    @Override
    @Transactional
    public void returnMine(Long recordId) {
        String username = com.cloudlibrary.common.SecurityUtils.currentUsername();
        User user = userMapper.selectByUsername(username);
        BorrowRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException("记录不存在");
        if (!record.getUserId().equals(user.getUserId())) throw new BusinessException("无权限归还该记录");
        doReturn(record);
    }

    @Override
    @Transactional
    public void forceReturn(Long recordId) {
        BorrowRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException("记录不存在");
        doReturn(record);
    }

    private void doReturn(BorrowRecord record) {
        if (!"0".equals(record.getStatus()) || record.getReturnTime() != null) {
            throw new BusinessException("当前记录不可归还");
        }
        record.setReturnTime(LocalDateTime.now());
        record.setStatus("1");
        recordMapper.updateById(record);

        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            // 使用乐观锁增加库存
            bookMapper.increaseAvailableStock(record.getBookId());
            
            // 更新图书状态为可借
            if ("1".equals(book.getStatus())) {
                book.setStatus("0");
                bookMapper.updateById(book);
            }
        }
    }

    private com.github.pagehelper.PageInfo<BorrowRecordVO> toVoPage(List<BorrowRecord> records) {
        if (records.isEmpty()) {
            return new com.github.pagehelper.PageInfo<>(List.of());
        }

        List<Long> userIds = records.stream().map(BorrowRecord::getUserId).distinct().collect(Collectors.toList());
        List<Long> bookIds = records.stream().map(BorrowRecord::getBookId).distinct().collect(Collectors.toList());

        Map<Long, String> usernames = userMapper.selectAll().stream()
                .filter(u -> userIds.contains(u.getUserId()))
                .collect(Collectors.toMap(User::getUserId, User::getUsername, (a, b) -> a));
        Map<Long, String> bookNames = bookMapper.selectAll().stream()
                .filter(b -> bookIds.contains(b.getBookId()))
                .collect(Collectors.toMap(Book::getBookId, Book::getName, (a, b) -> a));

        LocalDateTime now = LocalDateTime.now();
        List<BorrowRecordVO> vos = records.stream().map(r -> {
            String computedStatus = r.getStatus();
            if (r.getReturnTime() == null && r.getDueTime() != null && r.getDueTime().isBefore(now)) {
                computedStatus = "2";
            }
            return new BorrowRecordVO(
                    r.getRecordId(), r.getUserId(), usernames.get(r.getUserId()), r.getBookId(), bookNames.get(r.getBookId()),
                    r.getBorrowTime(), r.getDueTime(), r.getReturnTime(), computedStatus
            );
        }).collect(Collectors.toList());

        return new com.github.pagehelper.PageInfo<>(vos);
    }
}

