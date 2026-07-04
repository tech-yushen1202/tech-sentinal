package org.tech.sentinel.demo.cluster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sentinel集群限流演示启动类
 * 支持集群模式：可以作为Token Server或Token Client运行
 * 通过启动参数指定：--sentinel.cluster.server=true 或 --sentinel.cluster.client=true
 */
@SpringBootApplication
public class SentinelDemoClusterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SentinelDemoClusterApplication.class, args);
    }

}
