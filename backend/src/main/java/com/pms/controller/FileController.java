package com.pms.controller;

import com.pms.common.PageResult;
import com.pms.common.Result;
import com.pms.dto.FileDTO;
import com.pms.entity.FileRecord;
import com.pms.service.FileRecordService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件管理控制器
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileRecordService fileRecordService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<FileRecord> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "description", required = false) String description) {
        log.info("上传文件: fileName={}, projectId={}", file.getOriginalFilename(), projectId);
        FileRecord record = fileRecordService.uploadFile(file, projectId, description);
        return Result.success("文件上传成功", record);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) {
        log.info("下载文件: id={}", id);

        FileRecord record = fileRecordService.getById(id);
        if (record == null) {
            throw new RuntimeException("文件不存在");
        }

        try (InputStream is = fileRecordService.downloadFile(id)) {
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            String fileName = URLEncoder.encode(record.getOriginalName(), StandardCharsets.UTF_8);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            response.setHeader(HttpHeaders.CONTENT_LENGTH, String.valueOf(record.getFileSize()));
            
            StreamUtils.copy(is, response.getOutputStream());
            response.flushBuffer();
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new RuntimeException("文件下载失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询文件列表
     */
    @GetMapping
    public Result<PageResult<FileDTO>> list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String fileName,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("查询文件列表: projectId={}, fileName={}", projectId, fileName);
        PageResult<FileDTO> result = fileRecordService.queryPage(projectId, fileName, pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 获取文件溯源信息
     */
    @GetMapping("/{id}/trace")
    public Result<FileDTO> getTrace(@PathVariable Long id) {
        log.info("获取文件溯源信息: id={}", id);
        FileDTO dto = fileRecordService.getFileTrace(id);
        return Result.success(dto);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("删除文件: id={}", id);
        fileRecordService.deleteFile(id);
        return Result.success("文件删除成功", null);
    }
}
