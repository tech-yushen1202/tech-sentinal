package org.tech.sentinel.demo.nacos.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 熔断降级演示控制器
 * 规则从Nacos配置中心读取
 */
@RestController
@RequestMapping("/degrade")
public class DegradeController {

    @GetMapping("/exception")
    public String exceptionDegradeTest() {
        try (Entry entry = SphU.entry("degrade-exception-test")) {
            if (Math.random() > 0.5) {
                throw new RuntimeException("模拟业务异常");
            }
            return "异常熔断测试 - 请求成功";
        } catch (BlockException e) {
            return "异常熔断测试 - 请求被熔断: " + e.getClass().getSimpleName();
        } catch (RuntimeException e) {
            return "异常熔断测试 - 业务异常: " + e.getMessage();
        }
    }

    @GetMapping("/slow")
    public String slowDegradeTest() throws InterruptedException {
        try (Entry entry = SphU.entry("degrade-slow-test")) {
            Thread.sleep(300);
            return "慢调用熔断测试 - 请求成功";
        } catch (BlockException e) {
            return "慢调用熔断测试 - 请求被熔断: " + e.getClass().getSimpleName();
        }
    }
}
