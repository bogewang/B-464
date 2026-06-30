package com.pms.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {

    /**
     * 上传文件
     * @param file 文件
     * @param subPath 子路径
     * @return 存储后的文件名
     */
    String upload(MultipartFile file, String subPath);

    /**
     * 下载文件
     * @param storagePath 存储路径
     * @return 输入流
     */
    InputStream download(String storagePath);

    /**
     * 删除文件
     * @param storagePath 存储路径
     * @return 是否成功
     */
    boolean delete(String storagePath);

    /**
     * 检查文件是否存在
     * @param storagePath 存储路径
     * @return 是否存在
     */
    boolean exists(String storagePath);

    /**
     * 获取存储类型
     * @return 存储类型
     */
    String getStorageType();
}
