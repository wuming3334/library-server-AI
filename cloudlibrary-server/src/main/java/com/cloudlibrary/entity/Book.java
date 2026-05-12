package com.cloudlibrary.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 图书实体类，用于存储图书信息
 */
@Data
public class Book {
    private Long bookId;              // 图书ID
    private String name;              // 书名
    private String author;            // 作者
    private String publisher;         // 出版社
    private String isbn;              // ISBN编号
    private Long categoryId;          // 分类ID
    private BigDecimal price;         // 价格
    private String description;       // 描述
    private String coverUrl;          // 封面URL

    /**
     * 0可借，1已借出，2下架
     */
    private String status;

    private Integer stock;            // 总库存
    private Integer availableStock;   // 可用库存

    // 动态字段：已借出数量（通过 SQL 子查询统计）
    private Integer borrowedCount;

    private Integer isRecommend;      // 是否推荐（0否，1是）
    private Integer deleted;          // 逻辑删除标记（0未删除，1已删除）

    private LocalDateTime createdAt;  // 创建时间
    private LocalDateTime updatedAt;  // 更新时间
}

