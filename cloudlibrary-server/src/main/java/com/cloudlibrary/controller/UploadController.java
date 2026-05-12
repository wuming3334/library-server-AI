package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import com.cloudlibrary.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传控制器，处理文件上传操作（如图书封面）
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private final OssUtil ossUtil;

    public UploadController(OssUtil ossUtil) {
        this.ossUtil = ossUtil;
    }

    /**
     * 上传图书封面图片（仅管理员可用）
     * @param file 上传的文件
     * @return 上传后的文件URL
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/book-cover")
    public Result<String> uploadBookCover(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        try {
            String url = ossUtil.uploadFile(file, "book-covers");
            return Result.success(url);
        } catch (Exception e) {
            log.error("上传图书封面失败", e);
            return Result.fail("上传失败: " + e.getMessage());
        }
    }
}

