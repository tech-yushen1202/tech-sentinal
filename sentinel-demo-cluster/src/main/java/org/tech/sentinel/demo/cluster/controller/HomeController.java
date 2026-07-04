package org.tech.sentinel.demo.cluster.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.cluster.ClusterStateManager;
import com.alibaba.csp.sentinel.slots.block.BlockException;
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
        apis.add("=== Sentinel集群限流演示 ===");
        apis.add("");
        apis.add("【集群限流】");
        apis.add("GET  /cluster/flow      - 集群限流测试");
        apis.add("GET  /cluster/state     - 查看当前集群角色");
        apis.add("");
        apis.add("【说明】");
        apis.add("1. 启动Token Server: java -jar xxx.jar --sentinel.cluster.server.enabled=true");
        apis.add("2. 启动Token Client: java -jar xxx.jar --sentinel.cluster.client.enabled=true");
        apis.add("3. 多Client共享同一限流阈值");
        return apis;
    }
}
