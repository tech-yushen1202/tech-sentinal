package org.tech.sentinel.demo.basic.config;

import com.alibaba.csp.sentinel.slots.block.authority.AuthorityRule;
import com.alibaba.csp.sentinel.slots.block.authority.AuthorityRuleManager;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import com.alibaba.csp.sentinel.slots.system.SystemRule;
import com.alibaba.csp.sentinel.slots.system.SystemRuleManager;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Sentinel配置类，用于初始化各种规则
 * 包括：流量控制规则、熔断降级规则、系统保护规则、授权规则、热点参数规则
 */
@Configuration
public class SentinelConfig {

    /**
     * 初始化所有Sentinel规则
     */
    @jakarta.annotation.PostConstruct
    public void initRules() {
        initFlowRules();
        initDegradeRules();
        initSystemRules();
        initAuthorityRules();
        initParamFlowRules();
    }

    /**
     * 初始化流量控制规则
     * 流量控制的目的是保护系统不被瞬时高并发请求冲垮
     * 支持QPS模式和线程数模式
     */
    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        FlowRule flowRule1 = new FlowRule();
        flowRule1.setResource("flow-qps-test");       // 资源名称，标识限流规则对应的保护资源
        flowRule1.setGrade(0);                        // 阈值类型：0=QPS模式，1=线程数模式
        flowRule1.setCount(5);                        // 阈值，QPS模式下表示每秒最多允许5个请求
        flowRule1.setLimitApp("default");             // 调用来源限制，default表示不区分来源
        flowRule1.setStrategy(0);                     // 流控策略：0=直接限流，1=关联限流，2=链路限流
        rules.add(flowRule1);

        FlowRule flowRule2 = new FlowRule();
        flowRule2.setResource("flow-thread-test");    // 资源名称
        flowRule2.setGrade(1);                        // 阈值类型：1=线程数模式
        flowRule2.setCount(3);                        // 阈值，线程数模式下表示最多允许3个并发线程
        flowRule2.setLimitApp("default");             // 调用来源限制
        rules.add(flowRule2);

        FlowRule flowRule3 = new FlowRule();
        flowRule3.setResource("flow-relation-test");  // 资源名称
        flowRule3.setGrade(0);                        // 阈值类型：0=QPS模式
        flowRule3.setCount(5);                        // 阈值
        flowRule3.setLimitApp("default");             // 调用来源限制
        flowRule3.setStrategy(1);                     // 流控策略：1=关联限流
        flowRule3.setRefResource("flow-qps-test");    // 关联的资源名称，当关联资源达到阈值时限流当前资源
        rules.add(flowRule3);

        FlowRuleManager.loadRules(rules);
        System.out.println("Flow rules initialized successfully");
    }

    /**
     * 初始化熔断降级规则
     * 当资源调用异常比例或慢调用比例超过阈值时，自动进行熔断
     */
    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        DegradeRule degradeRule1 = new DegradeRule();
        degradeRule1.setResource("degrade-exception-test");  // 资源名称
        degradeRule1.setGrade(2);                            // 熔断策略：0=慢调用比例，1=异常比例，2=异常数
        degradeRule1.setCount(0.5);                          // 阈值：异常比例模式下为0.5表示50%异常率
        degradeRule1.setTimeWindow(10);                      // 熔断时长（秒），熔断后经过10秒尝试恢复
        degradeRule1.setMinRequestAmount(5);                 // 最小请求数，统计时间窗口内请求数>=5才触发熔断
        degradeRule1.setStatIntervalMs(10000);               // 统计时间窗口（毫秒），10000=10秒
        rules.add(degradeRule1);

        DegradeRule degradeRule2 = new DegradeRule();
        degradeRule2.setResource("degrade-slow-test");       // 资源名称
        degradeRule2.setGrade(0);                            // 熔断策略：0=慢调用比例
        degradeRule2.setCount(200);                          // 阈值：慢调用模式下为200表示响应时间超过200ms为慢调用
        degradeRule2.setTimeWindow(10);                      // 熔断时长（秒）
        degradeRule2.setMinRequestAmount(5);                 // 最小请求数
        degradeRule2.setStatIntervalMs(10000);               // 统计时间窗口（毫秒）
        degradeRule2.setSlowRatioThreshold(0.5);             // 慢调用比例阈值，0.5表示50%的请求为慢调用时触发熔断
        rules.add(degradeRule2);

        DegradeRuleManager.loadRules(rules);
        System.out.println("Degrade rules initialized successfully");
    }

    /**
     * 初始化系统保护规则
     * 从系统维度进行资源保护，防止整个系统被压垮
     * 包括：CPU使用率、线程数、入口QPS、平均响应时间等维度
     */
    private void initSystemRules() {
        List<SystemRule> rules = new ArrayList<>();

        SystemRule systemRule = new SystemRule();
        systemRule.setHighestSystemLoad(-1);  // 系统最高负载（-1表示不限制），超过此值时触发系统保护
        systemRule.setAvgRt(-1);              // 入口请求平均响应时间（毫秒，-1表示不限制），超过此值时限流
        systemRule.setMaxThread(-1);          // 入口最大并发线程数（-1表示不限制），超过此值时限流
        systemRule.setQps(-1);                // 入口总QPS（-1表示不限制），超过此值时限流
        rules.add(systemRule);

        SystemRuleManager.loadRules(rules);
        System.out.println("System rules initialized successfully");
    }

    /**
     * 初始化授权规则
     * 黑白名单控制，允许或拒绝特定来源的请求
     */
    private void initAuthorityRules() {
        List<AuthorityRule> rules = new ArrayList<>();

        AuthorityRule authorityRule = new AuthorityRule();
        authorityRule.setResource("authority-test");  // 资源名称
        authorityRule.setStrategy(0);                 // 授权策略：0=白名单模式（允许指定来源），1=黑名单模式（拒绝指定来源）
        authorityRule.setLimitApp("appA,appB");       // 授权的应用列表，多个应用用逗号分隔
        rules.add(authorityRule);

        AuthorityRuleManager.loadRules(rules);
        System.out.println("Authority rules initialized successfully");
    }

    /**
     * 初始化热点参数规则
     * 对请求中的热点参数进行精确限流
     */
    private void initParamFlowRules() {
        List<ParamFlowRule> rules = new ArrayList<>();

        ParamFlowRule paramFlowRule = new ParamFlowRule();
        paramFlowRule.setResource("hot-param-test");  // 资源名称
        paramFlowRule.setParamIdx(0);                 // 热点参数索引，0表示第一个参数
        paramFlowRule.setGrade(0);                    // 阈值类型：0=QPS模式，1=线程数模式
        paramFlowRule.setCount(5);                    // 阈值，每个参数值的QPS上限

        rules.add(paramFlowRule);

        ParamFlowRuleManager.loadRules(rules);
        System.out.println("Param flow rules initialized successfully");
    }

}