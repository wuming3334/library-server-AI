package com.cloudlibrary;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 云图书馆应用启动类
 */
@SpringBootApplication
@MapperScan("com.cloudlibrary.mapper") // 扫描MyBatis Mapper接口
@EnableCaching // 启用Spring Cache
public class CloudLibraryApplication {
    /**
     * 应用入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(CloudLibraryApplication.class, args);
    }
}

