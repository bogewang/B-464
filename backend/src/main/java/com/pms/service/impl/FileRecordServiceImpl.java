package com.pms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.ErrorCode;
import com.pms.common.PageResult;
import com.pms.dto.FileDTO;
import com.pms.entity.FileRecord;
import com.pms.entity.Project;
import com.pms.exception.BusinessException;
import com.pms.mapper.FileRecordMapper;
import com.pms.service.FileRecordService;
import com.pms.service.FileStorageService;
import com.pms.service.ProjectService;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件记录服务实现
 */
@Service
public class FileRecordServiceImpl extends ServiceImpl<FileRecordMapper, FileRecord> implements FileRecordService {

    private static final Logger log = LoggerFactory.getLogger(FileRecordServiceImpl.class);

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ProjectService projectService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileRecord uploadFile(MultipartFile file, Long projectId, String description) {
        log.info("上传文件: originalName={}, projectId={}", file.getOriginalFilename(), projectId);

        // 验证项目存在
        if (projectId != null) {
            projectService.getProjectById(projectId);
        }

        try {
            // 上传文件到存储
            String subPath = "files/" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String storagePath = fileStorageService.upload(file, subPath);

            // 计算MD5
            String md5 = DigestUtils.md5DigestAsHex(file.getInputStream());

            // 创建文件记录
            FileRecord record = new FileRecord();
            record.setCode(generateCode());
            record.setOriginalName(file.getOriginalFilename());
            record.setStorageName(storagePath.substring(storagePath.lastIndexOf("/") + 1));
            record.setStoragePath(storagePath);
            record.setStorageType(fileStorageService.getStorageType());
            record.setFileSize(file.getSize());
            record.setContentType(file.getContentType());
            record.setExtension(FilenameUtils.getExtension(file.getOriginalFilename()));
            record.setProjectId(projectId);
            record.setUploader("system");
            record.setUploadTime(LocalDateTime.now());
            record.setDownloadCount(0);
            record.setDescription(description);
            record.setMd5(md5);
            record.setStatus(1);

            this.save(record);
            log.info("文件记录保存成功: id={}, code={}", record.getId(), record.getCode());

            return record;

        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, e.getMessage());
        }
    }

    @Override
    public InputStream downloadFile(Long id) {
        log.info("下载文件: id={}", id);

        FileRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_EXIST);
        }

        // 增加下载次数
        baseMapper.incrementDownloadCount(id);

        return fileStorageService.download(record.getStoragePath());
    }

    @Override
    public PageResult<FileDTO> queryPage(Long projectId, String fileName, Integer pageNum, Integer pageSize) {
        log.info("查询文件列表: projectId={}, fileName={}", projectId, fileName);

        LambdaQueryWrapper<FileRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (projectId != null) {
            wrapper.eq(FileRecord::getProjectId, projectId);
        }
        if (StringUtils.hasText(fileName)) {
            wrapper.like(FileRecord::getOriginalName, fileName);
        }
        wrapper.eq(FileRecord::getStatus, 1);
        wrapper.orderByDesc(FileRecord::getUploadTime);

        Page<FileRecord> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        Page<FileRecord> result = this.page(page, wrapper);

        // 转换为DTO
        List<FileDTO> dtoList = result.getRecords().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtoList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public FileDTO getFileTrace(Long id) {
        log.info("获取文件溯源信息: id={}", id);

        FileRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_EXIST);
        }

        return toDTO(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long id) {
        log.info("删除文件: id={}", id);

        FileRecord record = this.getById(id);
        if (record == null) {
            throw new BusinessException(ErrorCode.FILE_NOT_EXIST);
        }

        // 删除物理文件
        fileStorageService.delete(record.getStoragePath());

        // 删除记录
        this.removeById(id);
        log.info("文件删除成功: id={}", id);
    }

    private String generateCode() {
        return "FILE" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    private FileDTO toDTO(FileRecord record) {
        FileDTO dto = new FileDTO();
        dto.setId(record.getId());
        dto.setCode(record.getCode());
        dto.setOriginalName(record.getOriginalName());
        dto.setStorageName(record.getStorageName());
        dto.setStoragePath(record.getStoragePath());
        dto.setStorageType(record.getStorageType());
        dto.setFileSize(record.getFileSize());
        dto.setContentType(record.getContentType());
        dto.setExtension(record.getExtension());
        dto.setProjectId(record.getProjectId());
        dto.setUploader(record.getUploader());
        dto.setUploadTime(record.getUploadTime() != null ? 
                record.getUploadTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        dto.setDownloadCount(record.getDownloadCount());
        dto.setDescription(record.getDescription());
        dto.setMd5(record.getMd5());
        dto.setStatus(record.getStatus());
        dto.setCreateTime(record.getCreateTime() != null ?
                record.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);

        // 获取项目名称
        if (record.getProjectId() != null) {
            try {
                Project project = projectService.getById(record.getProjectId());
                if (project != null) {
                    dto.setProjectName(project.getName());
                }
            } catch (Exception e) {
                // 忽略
            }
        }

        return dto;
    }
}
