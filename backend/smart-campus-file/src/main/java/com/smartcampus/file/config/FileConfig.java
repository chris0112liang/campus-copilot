package com.smartcampus.file.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file")
public class FileConfig {

    private Storage storage;
    private Upload upload;

    @Data
    public static class Upload {
        private Long maxSize;
        private java.util.List<String> allowedTypes;
    }

    @Data
    public static class Storage {
        private String type;
        private Local local;
        private Oss oss;

        @Data
        public static class Local {
            private String basePath;
            private String urlPrefix;
        }

        @Data
        public static class Oss {
            private String endpoint;
            private String accessKeyId;
            private String accessKeySecret;
            private String bucketName;
            private String bucket;
            private String urlPrefix;
        }
    }
}
