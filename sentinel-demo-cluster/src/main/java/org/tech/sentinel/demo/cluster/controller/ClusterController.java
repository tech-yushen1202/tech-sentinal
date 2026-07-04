package org.tech.sentinel.demo.cluster.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 集群限流演示控制器
 * 演示Sentinel的集群限流功能
 * 多个客户端共享同一限流阈值，由Token Server统一控制
 */
@RestController
@RequestMapping("/cluster")
public class ClusterController {

    @Value("${sentinel.cluster.client.enabled:true}")
    private boolean clientEnabled;

    @Value("${sentinel.cluster.client.server-addr:localhost:10087}")
    private String serverAddr;

    /**
     * 集群限流测试接口
     * 所有连接到同一Token Server的客户端共享此限流阈值
     */
    @GetMapping("/flow")
    public String clusterFlowTest() {
        try (Entry entry = SphU.entry("cluster-flow-test")) {
            return "集群限流测试 - 请求成功";
        } catch (BlockException e) {
            return "集群限流测试 - 请求被限流: " + e.getClass().getSimpleName();
        }
    }

    /**
     * 查看当前集群配置状态
     */
    @GetMapping("/state")
    public Map<String, Object> getClusterState() {
        Map<String, Object> state = new HashMap<>();
        
        state.put("clientEnabled", clientEnabled);
        state.put("serverAddr", serverAddr);
        state.put("role", clientEnabled ? "TOKEN_CLIENT" : "NOT_STARTED");
        state.put("description", clientEnabled 
            ? "当前实例作为Token Client运行，向Token Server请求token"
            : "集群模式未启动");
        
        return state;
    }

    /**
     * 本地限流对比测试接口
     * 用于对比集群限流和本地限流的差异
     */
    @GetMapping("/local")
    public String localFlowTest() {
        try (Entry entry = SphU.entry("local-flow-test")) {
            return "本地限流测试 - 请求成功";
        } catch (BlockException e) {
            return "本地限流测试 - 请求被限流";
        }
    }

}