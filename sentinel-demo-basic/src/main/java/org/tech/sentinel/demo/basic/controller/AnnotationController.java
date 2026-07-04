package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

/**
 * 注解式资源演示控制器
 * @SentinelResource注解是Sentinel提供的声明式资源定义方式
 * 支持配置blockHandler（限流兜底）、fallback（异常兜底）、defaultFallback等
 */
@RestController
@RequestMapping("/annotation")
public class AnnotationController {

    private final Random random = new Random();

    /**
     * 基础注解使用示例
     * @SentinelResource仅指定resource名称
     */
    @GetMapping("/basic")
    @SentinelResource(value = "annotation-basic")
    public String basicAnnotation() {
        return "基础注解测试 - 请求成功";
    }

    /**
     * 带blockHandler的注解使用示例
     * blockHandler用于处理限流/熔断时的降级逻辑
     */
    @GetMapping("/blockHandler")
    @SentinelResource(value = "annotation-blockHandler", 
                      blockHandler = "blockHandlerMethod")
    public String blockHandlerAnnotation() {
        return "BlockHandler注解测试 - 请求成功";
    }

    /**
     * blockHandler方法必须与原方法在同一个类中
     * 参数列表必须与原方法一致，并在末尾添加BlockException参数
     */
    public String blockHandlerMethod(BlockException e) {
        return "BlockHandler兜底 - 请求被限流/熔断: " + e.getClass().getSimpleName();
    }

    /**
     * 带fallback的注解使用示例
     * fallback用于处理业务异常时的降级逻辑
     */
    @GetMapping("/fallback")
    @SentinelResource(value = "annotation-fallback",
                      fallback = "fallbackMethod")
    public String fallbackAnnotation() {
        if (random.nextBoolean()) {
            throw new RuntimeException("模拟业务异常");
        }
        return "Fallback注解测试 - 请求成功";
    }

    /**
     * fallback方法必须与原方法在同一个类中
     * 参数列表必须与原方法一致，并在末尾添加Throwable参数
     */
    public String fallbackMethod(Throwable e) {
        return "Fallback兜底 - 业务异常: " + e.getMessage();
    }

    /**
     * 同时使用blockHandler和fallback
     * blockHandler处理限流/熔断，fallback处理业务异常
     */
    @GetMapping("/both")
    @SentinelResource(value = "annotation-both",
                      blockHandler = "bothBlockHandler",
                      fallback = "bothFallback")
    public String bothAnnotation() {
        if (random.nextBoolean()) {
            throw new RuntimeException("模拟业务异常");
        }
        return "BlockHandler+Fallback注解测试 - 请求成功";
    }

    public String bothBlockHandler(BlockException e) {
        return "Both测试 - 请求被限流/熔断: " + e.getClass().getSimpleName();
    }

    public String bothFallback(Throwable e) {
        return "Both测试 - 业务异常: " + e.getMessage();
    }

    /**
     * 使用defaultFallback
     * defaultFallback是类级别的兜底方法，当没有指定fallback时使用
     */
    @GetMapping("/defaultFallback")
    @SentinelResource(value = "annotation-defaultFallback",
                      defaultFallback = "defaultFallbackMethod")
    public String defaultFallbackAnnotation() {
        if (random.nextBoolean()) {
            throw new RuntimeException("模拟业务异常");
        }
        return "DefaultFallback注解测试 - 请求成功";
    }

    /**
     * defaultFallback方法必须与原方法在同一个类中
     * 只能有一个Throwable参数，不能有其他参数
     */
    public String defaultFallbackMethod(Throwable e) {
        return "DefaultFallback兜底 - 发生异常: " + e.getMessage();
    }

    /**
     * 带参数的注解使用示例
     */
    @GetMapping("/withParam")
    @SentinelResource(value = "annotation-withParam",
                      blockHandler = "withParamBlockHandler",
                      fallback = "withParamFallback")
    public String withParamAnnotation(@RequestParam("id") Long id, 
                                      @RequestParam("name") String name) {
        if (random.nextBoolean()) {
            throw new RuntimeException("模拟业务异常，id=" + id);
        }
        return "带参数注解测试 - id=" + id + ", name=" + name + ", 请求成功";
    }

    public String withParamBlockHandler(Long id, String name, BlockException e) {
        return "带参数BlockHandler兜底 - id=" + id + ", name=" + name + ", 请求被限流";
    }

    public String withParamFallback(Long id, String name, Throwable e) {
        return "带参数Fallback兜底 - id=" + id + ", name=" + name + ", 异常: " + e.getMessage();
    }

    /**
     * 使用blockHandlerClass指定外部类作为blockHandler
     * 当blockHandler方法需要复用或逻辑复杂时使用
     */
    @GetMapping("/externalBlockHandler")
    @SentinelResource(value = "annotation-external",
                      blockHandler = "externalBlockHandler",
                      blockHandlerClass = ExternalBlockHandler.class)
    public String externalBlockHandlerAnnotation() {
        return "外部BlockHandler测试 - 请求成功";
    }

    /**
     * 外部BlockHandler类
     * 方法必须是static的
     */
    public static class ExternalBlockHandler {
        public static String externalBlockHandler(BlockException e) {
            return "外部BlockHandler兜底 - 请求被限流/熔断: " + e.getClass().getSimpleName();
        }
    }

}
