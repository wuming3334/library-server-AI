package com.cloudlibrary.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class BookSaveDTO {
    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String author;

    @Size(max = 100)
    private String publisher;

    @Size(max = 20)
    private String isbn;

    private Long categoryId;

    private BigDecimal price;

    private String description;

    private String coverUrl;

    @NotNull
    private String status; // 0/1/2

    private Integer stock;
    private Integer availableStock;

    private Integer isRecommend;
}

