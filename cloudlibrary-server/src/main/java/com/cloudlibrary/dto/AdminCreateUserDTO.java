package com.cloudlibrary.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class AdminCreateUserDTO {
    @NotBlank
    @Size(min = 3, max = 32)
    private String username;

    @Size(max = 32)
    private String nickname;
}

