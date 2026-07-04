package org.tech.sentinel.demo.nacos.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 热点参数限流演示控制器
 * 规则从Nacos配置中心读取
 */
@RestController
@RequestMapping("/hotparam")
public class HotParamController {

    @GetMapping("/test")
    public String hotParamTest(@RequestParam String param) {
        try (Entry entry = SphU.entry("hot-param-test")) {
            return "热点参数测试 - 参数: " + param + ", 请求成功";
        } catch (BlockException e) {
            return "热点参数测试 - 参数: " + param + ", 请求被限流";
        }
    }
}
