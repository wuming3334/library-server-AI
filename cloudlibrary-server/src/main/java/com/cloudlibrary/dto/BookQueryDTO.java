package com.cloudlibrary.dto;

import lombok.Data;

@Data
public class BookQueryDTO {
    private long page = 1;
    private long size = 10;
    private String keyword;
    private Long categoryId;
}

