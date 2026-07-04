package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.EntryType;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowItem;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 热点参数限流演示控制器
 * 热点参数限流（Param Flow）是Sentinel的特色功能
 * 可以对请求中的热点参数进行精确限流，支持参数例外项配置
 */
@RestController
@RequestMapping("/hotparam")
public class HotParamController {

    /**
     * 测试热点参数限流
     * 对第一个参数进行限流，QPS阈值为5
     * @param param1 热点参数1
     * @param param2 普通参数
     */
    @GetMapping("/test")
    public String hotParamTest(@RequestParam String param1, @RequestParam(required = false) String param2) {
        try (Entry entry = SphU.entry("hot-param-test", EntryType.IN, 1, param1)) {
            return "热点参数测试 - param1=" + param1 + ", param2=" + param2 + ", 请求成功";
        } catch (BlockException e) {
            return "热点参数测试 - param1=" + param1 + ", 请求被限流";
        }
    }

    /**
     * 使用注解方式进行热点参数限流
     * @SentinelResource注解支持参数级别的限流
     */
    @GetMapping("/annotation")
    @SentinelResource(value = "hot-param-annotation-test", 
                      blockHandler = "hotParamBlockHandler")
    public String annotationTest(@RequestParam String param1, 
                                 @RequestParam(required = false) String param2) {
        return "注解热点参数测试 - param1=" + param1 + ", param2=" + param2 + ", 请求成功";
    }

    /**
     * 热点参数限流的兜底处理方法
     */
    public String hotParamBlockHandler(String param1, String param2, BlockException e) {
        return "注解热点参数测试 - param1=" + param1 + ", 请求被限流: " + e.getClass().getSimpleName();
    }

    /**
     * 设置热点参数限流规则（带例外项）
     * 例外项可以为特定参数值设置不同的限流阈值
     * @param resource 资源名称
     * @param paramIdx 参数索引（从0开始）
     * @param count 默认限流阈值
     */
    @PostMapping("/setRule")
    public String setRule(@RequestParam String resource, 
                          @RequestParam int paramIdx, 
                          @RequestParam int count) {
        List<ParamFlowRule> rules = new ArrayList<>();
        
        ParamFlowRule rule = new ParamFlowRule();
        rule.setResource(resource);
        rule.setParamIdx(paramIdx);
        rule.setGrade(0);
        rule.setCount(count);
        
        List<ParamFlowItem> exceptions = new ArrayList<>();
        
        ParamFlowItem exceptionItem = new ParamFlowItem();
        exceptionItem.setObject(String.valueOf("special"));
        exceptionItem.setClassType(String.class.getName());
        exceptionItem.setCount(20);
        exceptions.add(exceptionItem);
        
        rule.setParamFlowItemList(exceptions);
        
        rules.add(rule);
        
        ParamFlowRuleManager.loadRules(rules);
        return "热点参数规则设置成功: resource=" + resource + ", paramIdx=" + paramIdx + ", count=" + count;
    }

    /**
     * 设置多个参数的热点限流规则
     * @param resource 资源名称
     */
    @PostMapping("/setMultiParamRule")
    public String setMultiParamRule(@RequestParam String resource) {
        List<ParamFlowRule> rules = new ArrayList<>();
        
        ParamFlowRule rule1 = new ParamFlowRule();
        rule1.setResource(resource);
        rule1.setParamIdx(0);
        rule1.setGrade(0);
        rule1.setCount(10);
        rules.add(rule1);
        
        ParamFlowRule rule2 = new ParamFlowRule();
        rule2.setResource(resource);
        rule2.setParamIdx(1);
        rule2.setGrade(0);
        rule2.setCount(5);
        rules.add(rule2);
        
        ParamFlowRuleManager.loadRules(rules);
        return "多参数热点规则设置成功: resource=" + resource;
    }

    /**
     * 获取当前热点参数限流规则
     */
    @GetMapping("/rules")
    public List<ParamFlowRule> getRules() {
        return ParamFlowRuleManager.getRules();
    }

    /**
     * 清除所有热点参数限流规则
     */
    @PostMapping("/clearRules")
    public String clearRules() {
        ParamFlowRuleManager.loadRules(new ArrayList<>());
        return "热点参数规则已清除";
    }

    /**
     * 测试例外项功能
     * 当param1为"special"时，限流阈值更高（20）
     * 其他值限流阈值为5
     */
    @GetMapping("/testException")
    public String testException(@RequestParam String param1) {
        try (Entry entry = SphU.entry("hot-param-test", EntryType.IN, 1, param1)) {
            return "例外项测试 - param1=" + param1 + ", 请求成功";
        } catch (BlockException e) {
            return "例外项测试 - param1=" + param1 + ", 请求被限流";
        }
    }

}
