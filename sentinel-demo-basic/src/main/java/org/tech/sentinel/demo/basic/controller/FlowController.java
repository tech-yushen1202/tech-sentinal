package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 流量控制演示控制器
 * 流量控制（Flow Control）是Sentinel的核心功能之一
 * 用于保护系统不被瞬时高并发请求冲垮，支持多种限流模式
 */
@RestController
@RequestMapping("/flow")
public class FlowController {

    /**
     * 基于QPS的流量控制测试
     * QPS（Queries Per Second）每秒查询率
     * 配置：每秒最多允许5个请求
     */
    @GetMapping("/qps")
    public String qpsTest() {
        try (Entry entry = SphU.entry("flow-qps-test")) {
            return "QPS测试 - 请求成功";
        } catch (BlockException e) {
            return "QPS测试 - 请求被限流";
        }
    }

    /**
     * 基于线程数的流量控制测试
     * 当调用该资源的线程数达到阈值时，新的请求会被拒绝
     * 配置：最多允许3个并发线程
     */
    @GetMapping("/thread")
    public String threadTest() {
        try (Entry entry = SphU.entry("flow-thread-test")) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "线程数测试 - 请求成功";
        } catch (BlockException e) {
            return "线程数测试 - 请求被限流";
        }
    }

    /**
     * 基于关联资源的流量控制测试
     * 当关联资源（flow-qps-test）的QPS达到阈值时，本资源被限流
     * 用于保护核心资源，当核心资源压力大时，限制非核心资源的访问
     */
    @GetMapping("/relation")
    public String relationTest() {
        try (Entry entry = SphU.entry("flow-relation-test")) {
            return "关联限流测试 - 请求成功";
        } catch (BlockException e) {
            return "关联限流测试 - 请求被限流";
        }
    }

    /**
     * 使用注解方式进行流量控制
     * @SentinelResource注解提供了声明式的资源定义和限流配置
     */
    @GetMapping("/annotation")
    @SentinelResource(value = "flow-annotation-test", blockHandler = "flowAnnotationHandler")
    public String annotationTest() {
        return "注解限流测试 - 请求成功";
    }

    /**
     * 注解限流的兜底处理方法
     * 当请求被限流时，会调用此方法返回兜底结果
     */
    public String flowAnnotationHandler(BlockException e) {
        return "注解限流测试 - 请求被限流: " + e.getClass().getSimpleName();
    }

    /**
     * 动态添加流量控制规则
     * 演示如何在运行时动态添加限流规则
     */
    @PostMapping("/addRule")
    public String addRule(@RequestParam String resource, @RequestParam int count) {
        List<FlowRule> rules = new ArrayList<>();
        
        FlowRule rule = new FlowRule();
        rule.setResource(resource);
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        rule.setCount(count);
        rule.setLimitApp("default");
        rule.setStrategy(RuleConstant.STRATEGY_DIRECT);
        rules.add(rule);
        
        FlowRuleManager.loadRules(rules);
        return "规则添加成功: resource=" + resource + ", count=" + count;
    }

    /**
     * 获取当前所有流量控制规则
     */
    @GetMapping("/rules")
    public List<FlowRule> getRules() {
        return FlowRuleManager.getRules();
    }

}
