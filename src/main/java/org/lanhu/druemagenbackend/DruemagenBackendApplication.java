package org.lanhu.druemagenbackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.lanhu.druemagenbackend.mapper")
public class DruemagenBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(DruemagenBackendApplication.class, args);
    }
}