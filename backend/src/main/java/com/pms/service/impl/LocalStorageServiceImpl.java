package com.pms.service.impl;

import com.pms.config.StorageConfig;
import com.pms.exception.BusinessException;
import com.pms.service.FileStorageService;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 本地文件存储服务实现
 */
@Service
public class LocalStorageServiceImpl implements FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageServiceImpl.class);

    @Autowired
    private StorageConfig storageConfig;

    @Override
    public String upload(MultipartFile file, String subPath) {
        log.info("上传文件到本地: originalName={}, subPath={}", file.getOriginalFilename(), subPath);

        try {
            // 生成存储文件名
            String originalName = file.getOriginalFilename();
            String extension = FilenameUtils.getExtension(originalName);
            String storageName = UUID.randomUUID().toString().replace("-", "") + "." + extension;

            // 构建存储路径
            String basePath = storageConfig.getLocal().getPath();
            Path targetDir = Paths.get(basePath, subPath);
            
            // 创建目录
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            // 保存文件
            Path targetPath = targetDir.resolve(storageName);
            file.transferTo(targetPath.toFile());

            String storagePath = subPath + "/" + storageName;
            log.info("文件上传成功: storagePath={}", storagePath);
            
            return storagePath;

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    @Override
    public InputStream download(String storagePath) {
        log.info("下载文件: storagePath={}", storagePath);

        try {
            String basePath = storageConfig.getLocal().getPath();
            Path filePath = Paths.get(basePath, storagePath);
            
            if (!Files.exists(filePath)) {
                throw new BusinessException("文件不存在");
            }

            return new FileInputStream(filePath.toFile());

        } catch (FileNotFoundException e) {
            log.error("文件不存在: {}", storagePath);
            throw new BusinessException("文件不存在");
        }
    }

    @Override
    public boolean delete(String storagePath) {
        log.info("删除文件: storagePath={}", storagePath);

        try {
            String basePath = storageConfig.getLocal().getPath();
            Path filePath = Paths.get(basePath, storagePath);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", storagePath);
                return true;
            }
            return false;

        } catch (IOException e) {
            log.error("文件删除失败", e);
            return false;
        }
    }

    @Override
    public boolean exists(String storagePath) {
        String basePath = storageConfig.getLocal().getPath();
        Path filePath = Paths.get(basePath, storagePath);
        return Files.exists(filePath);
    }

    @Override
    public String getStorageType() {
        return "local";
    }
}
