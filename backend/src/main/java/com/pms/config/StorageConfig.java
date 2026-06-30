package com.pms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 存储配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "storage")
public class StorageConfig {

    /**
     * 存储类型 local/remote
     */
    private String type = "local";

    /**
     * 本地存储配置
     */
    private LocalConfig local = new LocalConfig();

    /**
     * 远程存储配置
     */
    private RemoteConfig remote = new RemoteConfig();

    @Data
    public static class LocalConfig {
        /**
         * 本地存储路径
         */
        private String path = "/app/uploads";
    }

    @Data
    public static class RemoteConfig {
        /**
         * 远程存储端点
         */
        private String endpoint;

        /**
         * 访问密钥
         */
        private String accessKey;

        /**
         * 密钥
         */
        private String secretKey;

        /**
         * 存储桶
         */
        private String bucket;
    }
}
