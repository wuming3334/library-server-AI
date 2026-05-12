package com.cloudlibrary.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 阿里云OSS工具类，提供文件上传和删除功能
 */
@Slf4j
@Component
public class OssUtil {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;        // OSS服务地址

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;     // 访问密钥ID

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret; // 访问密钥密码

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;      // 存储空间名称

    /**
     * 上传文件到阿里云OSS
     * @param file 上传的文件
     * @param folder 文件夹路径（如：book-covers）
     * @return 文件的访问URL
     */
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        OSS ossClient = null;
        try {
            // 创建OSS客户端
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 完整路径
            String objectName = folder + "/" + fileName;

            // 上传文件
            InputStream inputStream = file.getInputStream();
            ossClient.putObject(bucketName, objectName, inputStream);

            // 返回访问URL
            String url = "https://" + bucketName + "." + endpoint + "/" + objectName;
            log.info("文件上传成功: {}", url);
            return url;

        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    /**
     * 删除OSS上的文件
     * @param fileUrl 文件URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }
        
        OSS ossClient = null;
        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            
            // 从URL中提取objectName
            String prefix = "https://" + bucketName + "." + endpoint + "/";
            if (fileUrl.startsWith(prefix)) {
                String objectName = fileUrl.substring(prefix.length());
                ossClient.deleteObject(bucketName, objectName);
                log.info("文件删除成功: {}", objectName);
            }
        } catch (Exception e) {
            log.error("文件删除失败", e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}
