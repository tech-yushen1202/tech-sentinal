package org.tech.sentinel.demo.nacos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sentinel Nacos数据源演示启动类
 * 演示如何将Sentinel规则配置存储在Nacos配置中心
 */
@SpringBootApplication
public class SentinelDemoNacosApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelDemoNacosApplication.class, args);
    }

}
