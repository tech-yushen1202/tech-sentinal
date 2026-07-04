package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.system.SystemRule;
import com.alibaba.csp.sentinel.slots.system.SystemRuleManager;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统保护演示控制器
 * 系统保护（System Protection）从系统维度进行资源保护，防止整个系统被压垮
 * 支持的维度：CPU使用率、线程数、入口QPS、平均响应时间、系统负载
 */
@RestController
@RequestMapping("/system")
public class SystemController {

    /**
     * 测试系统保护规则
     * 系统保护规则是全局规则，对所有资源生效
     */
    @GetMapping("/test")
    public String systemTest() {
        try (Entry entry = SphU.entry("system-test")) {
            return "系统保护测试 - 请求成功";
        } catch (BlockException e) {
            return "系统保护测试 - 请求被系统规则限流: " + e.getClass().getSimpleName();
        }
    }

    /**
     * 设置入口QPS限流规则
     * 限制所有入口的总QPS
     * @param qps QPS阈值
     */
    @PostMapping("/setQpsRule")
    public String setQpsRule(@RequestParam int qps) {
        List<SystemRule> rules = new ArrayList<>();
        
        SystemRule rule = new SystemRule();
        rule.setQps(qps);
        rule.setHighestSystemLoad(-1);
        rule.setAvgRt(-1);
        rule.setMaxThread(-1);
        rules.add(rule);
        
        SystemRuleManager.loadRules(rules);
        return "入口QPS限流规则设置成功: QPS阈值=" + qps;
    }

    /**
     * 设置平均响应时间限流规则
     * 当入口流量的平均响应时间超过阈值时触发限流
     * @param avgRt 平均响应时间阈值（毫秒）
     */
    @PostMapping("/setAvgRtRule")
    public String setAvgRtRule(@RequestParam int avgRt) {
        List<SystemRule> rules = new ArrayList<>();
        
        SystemRule rule = new SystemRule();
        rule.setAvgRt(avgRt);
        rule.setHighestSystemLoad(-1);
        rule.setMaxThread(-1);
        rule.setQps(-1);
        rules.add(rule);
        
        SystemRuleManager.loadRules(rules);
        return "平均响应时间限流规则设置成功: RT阈值=" + avgRt + "ms";
    }

    /**
     * 设置最大线程数限流规则
     * 限制所有入口的总线程数
     * @param maxThread 最大线程数阈值
     */
    @PostMapping("/setMaxThreadRule")
    public String setMaxThreadRule(@RequestParam int maxThread) {
        List<SystemRule> rules = new ArrayList<>();
        
        SystemRule rule = new SystemRule();
        rule.setMaxThread(maxThread);
        rule.setHighestSystemLoad(-1);
        rule.setAvgRt(-1);
        rule.setQps(-1);
        rules.add(rule);
        
        SystemRuleManager.loadRules(rules);
        return "最大线程数限流规则设置成功: 线程数阈值=" + maxThread;
    }

    /**
     * 设置系统负载限流规则
     * 当系统负载超过阈值时触发限流（仅Linux有效）
     * @param systemLoad 系统负载阈值
     */
    @PostMapping("/setSystemLoadRule")
    public String setSystemLoadRule(@RequestParam double systemLoad) {
        List<SystemRule> rules = new ArrayList<>();
        
        SystemRule rule = new SystemRule();
        rule.setHighestSystemLoad(systemLoad);
        rule.setAvgRt(-1);
        rule.setMaxThread(-1);
        rule.setQps(-1);
        rules.add(rule);
        
        SystemRuleManager.loadRules(rules);
        return "系统负载限流规则设置成功: 负载阈值=" + systemLoad;
    }

    /**
     * 获取当前系统保护规则
     */
    @GetMapping("/rules")
    public List<SystemRule> getRules() {
        return SystemRuleManager.getRules();
    }

    /**
     * 清除所有系统保护规则
     */
    @PostMapping("/clearRules")
    public String clearRules() {
        SystemRuleManager.loadRules(new ArrayList<>());
        return "系统保护规则已清除";
    }

}
