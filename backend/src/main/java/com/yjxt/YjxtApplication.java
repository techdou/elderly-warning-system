package com.yjxt;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 老年人慢性病监测预警系统启动类
 */
@SpringBootApplication
@MapperScan("com.yjxt.mapper")
@EnableScheduling
public class YjxtApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(YjxtApplication.class, args);
        System.out.println("========================================");
        System.out.println("  老年人慢性病监测预警系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}
