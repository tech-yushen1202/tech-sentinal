package org.tech.sentinel.demo.cluster.config;

import com.alibaba.csp.sentinel.cluster.ClusterStateManager;
import com.alibaba.csp.sentinel.cluster.client.DefaultClusterTokenClient;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientAssignConfig;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientConfig;
import com.alibaba.csp.sentinel.cluster.client.config.ClusterClientConfigManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel集群限流配置类
 * 演示集群限流功能：多个客户端共享同一限流阈值
 * 使用Token Client模式，连接到Token Server获取token
 */
@Configuration
public class ClusterConfig {

    @Value("${sentinel.cluster.client.enabled:true}")
    private boolean clientEnabled;

    @Value("${sentinel.cluster.client.server-addr:localhost:10087}")
    private String serverAddr;

    private DefaultClusterTokenClient tokenClient;

    /**
     * 初始化集群配置
     */
    @PostConstruct
    public void init() {
        initClusterFlowRules();
        
        if (clientEnabled) {
            initTokenClient();
        }
    }

    /**
     * 初始化集群限流规则
     * 注意：集群限流规则的clusterMode必须设置为true
     */
    private void initClusterFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        FlowRule clusterRule = new FlowRule();
        clusterRule.setResource("cluster-flow-test");
        clusterRule.setGrade(0);
        clusterRule.setCount(10);
        clusterRule.setLimitApp("default");
        clusterRule.setStrategy(0);
        clusterRule.setControlBehavior(0);
        clusterRule.setClusterMode(true);
        clusterRule.setClusterConfig(new com.alibaba.csp.sentinel.slots.block.flow.ClusterFlowConfig()
                .setThresholdType(0)
                .setFallbackToLocalWhenFail(true));

        rules.add(clusterRule);

        FlowRuleManager.loadRules(rules);
        System.out.println("Cluster flow rules initialized successfully");
    }

    /**
     * 初始化Token Client
     * Token Client向Token Server请求token，实现集群限流
     */
    private void initTokenClient() {
        ClusterStateManager.applyState(ClusterStateManager.CLUSTER_CLIENT);

        String[] addrParts = serverAddr.split(":");
        String host = addrParts[0];
        int port = addrParts.length > 1 ? Integer.parseInt(addrParts[1]) : 10087;

        ClusterClientConfigManager.applyNewConfig(new ClusterClientConfig()
                .setRequestTimeout(2000));

        ClusterClientConfigManager.applyNewAssignConfig(new ClusterClientAssignConfig()
                .setServerHost(host)
                .setServerPort(port));

        tokenClient = new DefaultClusterTokenClient();
        try {
            tokenClient.start();
            System.out.println("Token Client started, connecting to Server: " + serverAddr);
        } catch (Exception e) {
            System.out.println("Failed to start Token Client: " + e.getMessage());
        }
    }

    /**
     * 销毁Token Client
     */
    @PreDestroy
    public void destroy() {
        if (tokenClient != null) {
            try {
                tokenClient.stop();
            } catch (Exception e) {
                System.out.println("Failed to stop Token Client: " + e.getMessage());
            }
        }
    }

}