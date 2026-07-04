package org.tech.sentinel.demo.nacos.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 注解式资源保护演示控制器
 * 使用@SentinelResource注解定义资源
 */
@RestController
@RequestMapping("/annotation")
public class AnnotationController {

    @GetMapping("/test")
    @SentinelResource(value = "annotation-test", 
                      blockHandler = "blockHandler", 
                      fallback = "fallback")
    public String annotationTest(@RequestParam(defaultValue = "world") String name) {
        if ("error".equals(name)) {
            throw new RuntimeException("业务异常");
        }
        return "注解式测试 - Hello, " + name;
    }

    public String blockHandler(String name, BlockException e) {
        return "注解式测试 - 限流降级, 参数: " + name;
    }

    public String fallback(String name, Throwable e) {
        return "注解式测试 - 异常兜底, 参数: " + name + ", 异常: " + e.getMessage();
    }
}
