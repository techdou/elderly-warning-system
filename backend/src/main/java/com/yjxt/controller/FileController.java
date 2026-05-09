package com.yjxt.controller;

import com.yjxt.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${file.base-url:/api/uploads}")
    private String baseUrl;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;

        Path dirPath = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(datePath);
        try {
            Files.createDirectories(dirPath);
        } catch (IOException e) {
            log.error("创建上传目录失败: {}", dirPath, e);
            return Result.error("创建上传目录失败");
        }

        Path filePath = dirPath.resolve(newFilename);
        try {
            file.transferTo(filePath);
        } catch (IOException e) {
            log.error("保存上传文件失败: {}", filePath, e);
            return Result.error("保存上传文件失败");
        }

        String url = baseUrl + "/" + datePath + "/" + newFilename;
        log.info("文件上传成功: {}", url);
        return Result.success(url);
    }
}
