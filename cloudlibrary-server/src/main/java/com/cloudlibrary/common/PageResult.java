package com.cloudlibrary.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果类，用于封装分页查询的返回数据
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private List<T> records;  // 当前页数据列表
    private long total;       // 总记录数

    /**
     * 创建分页结果对象
     * @param records 数据列表
     * @param total 总记录数
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(List<T> records, long total) {
        return new PageResult<>(records, total);
    }
}

