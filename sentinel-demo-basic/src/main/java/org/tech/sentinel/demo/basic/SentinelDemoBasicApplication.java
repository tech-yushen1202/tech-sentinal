package org.tech.sentinel.demo.basic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sentinel基础功能演示启动类
 * 演示Sentinel的主要功能：流量控制、熔断降级、系统保护、授权控制、热点参数限流等
 */
@SpringBootApplication
public class SentinelDemoBasicApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelDemoBasicApplication.class, args);
    }

}
