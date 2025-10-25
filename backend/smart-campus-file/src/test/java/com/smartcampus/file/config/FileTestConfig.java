package com.smartcampus.file.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;

@TestConfiguration
@ComponentScan(basePackages = {
        "com.smartcampus.file",
        "com.smartcampus.system"
})
public class FileTestConfig {
}