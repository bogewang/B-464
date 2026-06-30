package com.pms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pms.common.PageResult;
import com.pms.dto.FileDTO;
import com.pms.entity.FileRecord;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件记录服务接口
 */
public interface FileRecordService extends IService<FileRecord> {

    /**
     * 上传文件
     */
    FileRecord uploadFile(MultipartFile file, Long projectId, String description);

    /**
     * 下载文件
     */
    InputStream downloadFile(Long id);

    /**
     * 分页查询文件
     */
    PageResult<FileDTO> queryPage(Long projectId, String fileName, Integer pageNum, Integer pageSize);

    /**
     * 获取文件溯源信息
     */
    FileDTO getFileTrace(Long id);

    /**
     * 删除文件
     */
    void deleteFile(Long id);
}
