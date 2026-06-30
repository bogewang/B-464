package com.pms.dto;

import lombok.Data;

/**
 * 文件DTO
 */
@Data
public class FileDTO {

    private Long id;

    private String code;

    private String originalName;

    private String storageName;

    private String storagePath;

    private String storageType;

    private Long fileSize;

    private String contentType;

    private String extension;

    private Long projectId;

    private String projectName;

    private String uploader;

    private String uploadTime;

    private Integer downloadCount;

    private String description;

    private String md5;

    private Integer status;

    private String createTime;
}
