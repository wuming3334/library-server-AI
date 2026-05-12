package com.cloudlibrary.dto;

import lombok.Data;

import jakarta.validation.constraints.Size;

@Data
public class UpdateProfileDTO {
    @Size(max = 32)
    private String nickname;
}

