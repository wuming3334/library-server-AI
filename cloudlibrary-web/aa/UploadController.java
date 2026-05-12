package com.cloudlibrary.controller;

import com.cloudlibrary.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${web.upload-path:./uploads/}")
    private String uploadPath;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/book-cover")
    public Result<String> uploadBookCover(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (StringUtils.hasText(original) && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String name = UUID.randomUUID() + ext;

        File dir = new File(uploadPath, "book-covers");
        if (!dir.exists() && !dir.mkdirs()) {
            return Result.fail("创建上传目录失败");
        }
        File dest = new File(dir, name);
        file.transferTo(dest);

        String url = "/uploads/book-covers/" + name;
        return Result.success(url);
    }
}

