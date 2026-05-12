package com.cloudlibrary.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class CategorySaveDTO {
    @NotBlank
    @Size(max = 50)
    private String name;
}

