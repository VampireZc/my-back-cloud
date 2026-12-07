package com.zc.search;

import com.zc.search.config.clientConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@MapperScan("com.zc.item.mapper")
@SpringBootApplication(scanBasePackages = {"com.zc.search", "com.zc.item.service"})
public class searchApplication {
    public static void main(String[] args) {
        SpringApplication.run(searchApplication.class, args);
    }
}
