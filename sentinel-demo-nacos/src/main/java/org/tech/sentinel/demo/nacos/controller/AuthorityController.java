package org.tech.sentinel.demo.nacos.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 授权控制演示控制器
 * 规则从Nacos配置中心读取
 */
@RestController
@RequestMapping("/authority")
public class AuthorityController {

    @GetMapping("/test")
    public String authorityTest(@RequestHeader(value = "X-Client-Name", defaultValue = "unknown") String clientName) {
        try (Entry entry = SphU.entry("authority-test")) {
            return "授权控制测试 - 客户端: " + clientName + ", 请求成功";
        } catch (BlockException e) {
            return "授权控制测试 - 客户端: " + clientName + ", 请求被拒绝";
        }
    }
}
