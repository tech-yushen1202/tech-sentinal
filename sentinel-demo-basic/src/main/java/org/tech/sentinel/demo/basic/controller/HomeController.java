package org.tech.sentinel.demo.basic.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 演示主页控制器
 * 提供项目所有可用API的清单和说明
 */
@RestController
@RequestMapping("/")
public class HomeController {

    /**
     * 主页，返回所有可用的API端点列表
     */
    @GetMapping
    public Map<String, Object> home() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("project", "Sentinel Demo Basic");
        result.put("description", "Sentinel基础功能演示项目");
        result.put("baseUrl", "http://localhost:8080");
        
        Map<String, Object> apis = new LinkedHashMap<>();
        
        Map<String, String> flowApis = new LinkedHashMap<>();
        flowApis.put("GET /flow/qps", "QPS流量控制测试（阈值5）");
        flowApis.put("GET /flow/thread", "线程数流量控制测试（阈值3）");
        flowApis.put("GET /flow/relation", "关联限流测试");
        flowApis.put("GET /flow/annotation", "注解式限流测试");
        flowApis.put("POST /flow/addRule", "动态添加限流规则");
        flowApis.put("GET /flow/rules", "获取所有限流规则");
        apis.put("流量控制 (Flow Control)", flowApis);
        
        Map<String, String> degradeApis = new LinkedHashMap<>();
        degradeApis.put("GET /degrade/exception", "异常比例熔断测试");
        degradeApis.put("GET /degrade/slow", "慢调用比例熔断测试");
        degradeApis.put("GET /degrade/annotation", "注解式熔断测试");
        degradeApis.put("GET /degrade/forceException", "强制触发异常熔断");
        degradeApis.put("GET /degrade/forceSlow", "强制触发慢调用熔断");
        apis.put("熔断降级 (Degrade)", degradeApis);
        
        Map<String, String> systemApis = new LinkedHashMap<>();
        systemApis.put("GET /system/test", "系统保护测试");
        systemApis.put("POST /system/setCpuRule", "设置CPU限流规则");
        systemApis.put("POST /system/setQpsRule", "设置入口QPS限流规则");
        systemApis.put("POST /system/setAvgRtRule", "设置平均响应时间规则");
        systemApis.put("POST /system/setMaxThreadRule", "设置最大线程数规则");
        systemApis.put("POST /system/setSystemLoadRule", "设置系统负载规则");
        systemApis.put("GET /system/rules", "获取系统保护规则");
        systemApis.put("POST /system/clearRules", "清除系统保护规则");
        apis.put("系统保护 (System Protection)", systemApis);
        
        Map<String, String> authorityApis = new LinkedHashMap<>();
        authorityApis.put("GET /authority/test", "授权控制测试（需X-Client-Name头）");
        authorityApis.put("POST /authority/setWhitelist", "设置白名单规则");
        authorityApis.put("POST /authority/setBlacklist", "设置黑名单规则");
        authorityApis.put("GET /authority/rules", "获取授权规则");
        authorityApis.put("POST /authority/clearRules", "清除授权规则");
        authorityApis.put("GET /authority/whitelistAccess", "白名单访问测试");
        apis.put("授权控制 (Authority)", authorityApis);
        
        Map<String, String> hotParamApis = new LinkedHashMap<>();
        hotParamApis.put("GET /hotparam/test", "热点参数限流测试");
        hotParamApis.put("GET /hotparam/annotation", "注解式热点参数限流");
        hotParamApis.put("POST /hotparam/setRule", "设置热点参数规则（带例外项）");
        hotParamApis.put("POST /hotparam/setMultiParamRule", "设置多参数热点规则");
        hotParamApis.put("GET /hotparam/rules", "获取热点参数规则");
        hotParamApis.put("POST /hotparam/clearRules", "清除热点参数规则");
        hotParamApis.put("GET /hotparam/testException", "例外项功能测试");
        apis.put("热点参数限流 (Hot Param Flow)", hotParamApis);
        
        Map<String, String> annotationApis = new LinkedHashMap<>();
        annotationApis.put("GET /annotation/basic", "基础注解使用");
        annotationApis.put("GET /annotation/blockHandler", "带blockHandler的注解");
        annotationApis.put("GET /annotation/fallback", "带fallback的注解");
        annotationApis.put("GET /annotation/both", "同时使用blockHandler和fallback");
        annotationApis.put("GET /annotation/defaultFallback", "使用defaultFallback");
        annotationApis.put("GET /annotation/withParam", "带参数的注解");
        annotationApis.put("GET /annotation/externalBlockHandler", "外部blockHandler");
        apis.put("注解式资源 (@SentinelResource)", annotationApis);
        
        result.put("apis", apis);
        
        Map<String, String> features = new LinkedHashMap<>();
        features.put("1. 流量控制", "基于QPS、线程数的限流，支持关联限流");
        features.put("2. 熔断降级", "基于异常比例、慢调用比例的熔断");
        features.put("3. 系统保护", "CPU、线程数、入口QPS等系统维度保护");
        features.put("4. 授权控制", "黑白名单控制，支持请求来源识别");
        features.put("5. 热点参数限流", "基于参数值的精确限流，支持例外项");
        features.put("6. 注解式资源", "@SentinelResource声明式资源定义");
        result.put("features", features);
        
        Map<String, String> usage = new LinkedHashMap<>();
        usage.put("启动方式", "mvn spring-boot:run");
        usage.put("Sentinel Dashboard", "访问 http://localhost:8858 (默认账号:sentinel/sentinel)");
        usage.put("测试限流", "快速多次访问 /flow/qps 可触发限流");
        usage.put("测试熔断", "访问 /degrade/forceException 5次以上可触发熔断");
        result.put("usage", usage);
        
        return result;
    }

}
