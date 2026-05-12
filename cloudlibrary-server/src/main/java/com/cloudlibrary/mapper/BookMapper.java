package com.cloudlibrary.mapper;

import com.cloudlibrary.entity.Book;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BookMapper {
    
    @Select("SELECT b.*, (SELECT COUNT(*) FROM borrow_record br WHERE br.book_id = b.book_id AND br.status = '0' AND br.deleted = 0) as borrowed_count FROM book b WHERE b.deleted = 0")
    List<Book> selectAll();

    /**
     * 条件查询图书列表（支持关键词搜索和分类筛选）
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @return 图书列表
     */
    @Select("<script>" +
            "SELECT b.*, (SELECT COUNT(*) FROM borrow_record br WHERE br.book_id = b.book_id AND br.status = '0' AND br.deleted = 0) as borrowed_count " +
            "FROM book b WHERE b.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (b.name LIKE CONCAT('%', #{keyword}, '%') OR b.author LIKE CONCAT('%', #{keyword}, '%') OR b.publisher LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "AND b.category_id = #{categoryId} " +
            "</if>" +
            "ORDER BY b.created_at DESC" +
            "</script>")
    List<Book> selectByCondition(@Param("keyword") String keyword, @Param("categoryId") Long categoryId);

    @Select("SELECT * FROM book WHERE book_id = #{id} AND deleted = 0")
    Book selectById(@Param("id") Long id);

    @Insert("INSERT INTO book(name, author, publisher, isbn, category_id, price, description, cover_url, status, stock, available_stock, is_recommend) " +
            "VALUES(#{name}, #{author}, #{publisher}, #{isbn}, #{categoryId}, #{price}, #{description}, #{coverUrl}, #{status}, #{stock}, #{availableStock}, #{isRecommend})")
    @Options(useGeneratedKeys = true, keyProperty = "bookId")
    int insert(Book book);

    @Update("UPDATE book SET name=#{name}, author=#{author}, publisher=#{publisher}, isbn=#{isbn}, category_id=#{categoryId}, " +
            "price=#{price}, description=#{description}, cover_url=#{coverUrl}, status=#{status}, stock=#{stock}, available_stock=#{availableStock}, is_recommend=#{isRecommend} WHERE book_id=#{bookId}")
    int updateById(Book book);

    @Delete("UPDATE book SET deleted = 1 WHERE book_id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE book SET available_stock = available_stock - 1 WHERE book_id = #{bookId} AND available_stock > 0")
    int decreaseAvailableStock(@Param("bookId") Long bookId);

    @Update("UPDATE book SET available_stock = available_stock + 1 WHERE book_id = #{bookId}")
    int increaseAvailableStock(@Param("bookId") Long bookId);
}

