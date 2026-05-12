package com.cloudlibrary.mapper;

import com.cloudlibrary.entity.BorrowRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BorrowRecordMapper {
    @Select("SELECT * FROM borrow_record WHERE deleted = 0")
    List<BorrowRecord> selectAll();

    @Select("SELECT * FROM borrow_record WHERE record_id = #{id} AND deleted = 0")
    BorrowRecord selectById(@Param("id") Long id);

    @Insert("INSERT INTO borrow_record(user_id, book_id, borrow_time, due_time, return_time, status) " +
            "VALUES(#{userId}, #{bookId}, #{borrowTime}, #{dueTime}, #{returnTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insert(BorrowRecord record);

    @Update("UPDATE borrow_record SET return_time=#{returnTime}, status=#{status} WHERE record_id=#{recordId}")
    int updateById(BorrowRecord record);
}

