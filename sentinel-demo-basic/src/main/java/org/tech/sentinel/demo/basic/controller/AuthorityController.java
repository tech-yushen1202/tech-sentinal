package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.authority.AuthorityRule;
import com.alibaba.csp.sentinel.slots.block.authority.AuthorityRuleManager;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 授权控制演示控制器
 * 授权控制（Authority）用于黑白名单控制，允许或拒绝特定来源的请求
 * 支持两种策略：白名单模式（允许指定来源）和黑名单模式（拒绝指定来源）
 */
@RestController
@RequestMapping("/authority")
public class AuthorityController {

    /**
     * 测试授权规则（白名单模式）
     * 只有来源为 appA 或 appB 的请求才能通过
     * 需要在请求头中添加 X-Client-Name: appA 或 X-Client-Name: appB
     */
    @GetMapping("/test")
    public String authorityTest(@RequestHeader(value = "X-Client-Name", defaultValue = "unknown") String clientName) {
        try (Entry entry = SphU.entry("authority-test")) {
            return "授权控制测试 - 请求成功";
        } catch (BlockException e) {
            return "授权控制测试 - 客户端: " + clientName + ", 请求被拒绝: " + e.getClass().getSimpleName();
        }
    }

    /**
     * 设置白名单规则
     * 只有指定的客户端可以访问资源
     * @param resource 资源名称
     * @param allowedApps 允许的客户端列表，逗号分隔
     */
    @PostMapping("/setWhitelist")
    public String setWhitelist(@RequestParam String resource, 
                               @RequestParam String allowedApps) {
        List<AuthorityRule> rules = new ArrayList<>();
        
        AuthorityRule rule = new AuthorityRule();
        rule.setResource(resource);
        rule.setStrategy(0);
        rule.setLimitApp(allowedApps);
        rules.add(rule);
        
        AuthorityRuleManager.loadRules(rules);
        return "白名单规则设置成功: resource=" + resource + ", allowed=" + allowedApps;
    }

    /**
     * 设置黑名单规则
     * 指定的客户端不能访问资源
     * @param resource 资源名称
     * @param blockedApps 拒绝的客户端列表，逗号分隔
     */
    @PostMapping("/setBlacklist")
    public String setBlacklist(@RequestParam String resource,
                               @RequestParam String blockedApps) {
        List<AuthorityRule> rules = new ArrayList<>();
        
        AuthorityRule rule = new AuthorityRule();
        rule.setResource(resource);
        rule.setStrategy(1);
        rule.setLimitApp(blockedApps);
        rules.add(rule);
        
        AuthorityRuleManager.loadRules(rules);
        return "黑名单规则设置成功: resource=" + resource + ", blocked=" + blockedApps;
    }

    /**
     * 获取当前授权规则
     */
    @GetMapping("/rules")
    public List<AuthorityRule> getRules() {
        return AuthorityRuleManager.getRules();
    }

    /**
     * 清除所有授权规则
     */
    @PostMapping("/clearRules")
    public String clearRules() {
        AuthorityRuleManager.loadRules(new ArrayList<>());
        return "授权规则已清除";
    }

    /**
     * 测试白名单访问（模拟合法客户端）
     * 通过Header指定合法的客户端名称
     */
    @GetMapping("/whitelistAccess")
    public String whitelistAccess(@RequestHeader(value = "X-Client-Name", defaultValue = "unknown") String clientName) {
        try (Entry entry = SphU.entry("authority-test")) {
            return "白名单访问测试 - 客户端: " + clientName + ", 请求成功";
        } catch (BlockException e) {
            return "白名单访问测试 - 客户端: " + clientName + ", 请求被拒绝";
        }
    }

}
