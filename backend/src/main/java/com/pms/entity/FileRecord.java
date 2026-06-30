package com.pms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.pms.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文件记录实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pms_file")
public class FileRecord extends BaseEntity {

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 存储文件名
     */
    private String storageName;

    /**
     * 存储路径
     */
    private String storagePath;

    /**
     * 存储类型 local-本地 remote-远程
     */
    private String storageType;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 内容类型
     */
    private String contentType;

    /**
     * 文件扩展名
     */
    private String extension;

    /**
     * 所属项目ID
     */
    private Long projectId;

    /**
     * 上传者
     */
    private String uploader;

    /**
     * 上传时间
     */
    private LocalDateTime uploadTime;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 文件描述
     */
    private String description;

    /**
     * 文件MD5（用于溯源）
     */
    private String md5;

    /**
     * 状态 0-删除 1-正常
     */
    private Integer status;
}
