package org.tech.sentinel.demo.nacos.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 流量控制演示控制器
 * 规则从Nacos配置中心读取
 */
@RestController
@RequestMapping("/flow")
public class FlowController {

    @GetMapping("/qps")
    public String qpsTest() {
        try (Entry entry = SphU.entry("flow-qps-test")) {
            return "QPS限流测试 - 请求成功";
        } catch (BlockException e) {
            return "QPS限流测试 - 请求被限流: " + e.getClass().getSimpleName();
        }
    }

    @GetMapping("/thread")
    public String threadTest() throws InterruptedException {
        try (Entry entry = SphU.entry("flow-thread-test")) {
            Thread.sleep(1000);
            return "线程数限流测试 - 请求成功";
        } catch (BlockException e) {
            return "线程数限流测试 - 请求被限流: " + e.getClass().getSimpleName();
        }
    }
}
