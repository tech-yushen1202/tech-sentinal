package org.tech.sentinel.demo.nacos.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 主页控制器 - 展示所有可用API
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public List<String> home() {
        List<String> apis = new ArrayList<>();
        apis.add("=== Sentinel Nacos数据源演示 ===");
        apis.add("");
        apis.add("【流量控制】");
        apis.add("GET  /flow/qps          - QPS限流测试");
        apis.add("GET  /flow/thread       - 线程数限流测试");
        apis.add("");
        apis.add("【熔断降级】");
        apis.add("GET  /degrade/exception - 异常比例熔断测试");
        apis.add("GET  /degrade/slow      - 慢调用熔断测试");
        apis.add("");
        apis.add("【授权控制】");
        apis.add("GET  /authority/test    - 授权规则测试 (需X-Client-Name头)");
        apis.add("");
        apis.add("【热点参数】");
        apis.add("GET  /hotparam/test?param=xxx - 热点参数限流测试");
        apis.add("");
        apis.add("【注解式】");
        apis.add("GET  /annotation/test?name=xxx - 注解式资源保护");
        apis.add("");
        apis.add("【说明】");
        apis.add("规则配置存储在Nacos中，修改Nacos配置即可动态更新规则");
        apis.add("Nacos配置示例文件位于: src/main/resources/nacos-config/");
        return apis;
    }
}
