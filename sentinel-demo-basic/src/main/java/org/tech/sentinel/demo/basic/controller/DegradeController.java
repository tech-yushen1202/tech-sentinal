package org.tech.sentinel.demo.basic.controller;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

/**
 * 熔断降级演示控制器
 * 熔断降级（Degrade）用于在资源调用出现异常时自动熔断，避免级联故障
 * 支持三种熔断策略：慢调用比例、异常比例、异常数
 */
@RestController
@RequestMapping("/degrade")
public class DegradeController {

    private final Random random = new Random();

    /**
     * 基于异常比例的熔断降级测试
     * 当异常比例超过50%（配置的阈值）时，触发熔断
     * 配置：异常比例0.5，时间窗口10秒
     */
    @GetMapping("/exception")
    public String exceptionTest() {
        try (Entry entry = SphU.entry("degrade-exception-test")) {
            if (random.nextBoolean()) {
                throw new RuntimeException("模拟业务异常");
            }
            return "异常比例熔断测试 - 请求成功";
        } catch (BlockException e) {
            return "异常比例熔断测试 - 请求被熔断: " + e.getClass().getSimpleName();
        } catch (RuntimeException e) {
            throw e;
        }
    }

    /**
     * 基于慢调用比例的熔断降级测试
     * 当慢调用比例超过50%且平均响应时间超过200ms时，触发熔断
     * 配置：慢调用阈值200ms，慢调用比例0.5，时间窗口10秒
     */
    @GetMapping("/slow")
    public String slowTest() {
        try (Entry entry = SphU.entry("degrade-slow-test")) {
            int sleepTime = random.nextInt(400);
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "慢调用熔断测试 - 请求成功，耗时: " + sleepTime + "ms";
        } catch (BlockException e) {
            return "慢调用熔断测试 - 请求被熔断: " + e.getClass().getSimpleName();
        }
    }

    /**
     * 使用注解方式进行熔断降级
     * @SentinelResource注解支持blockHandler（限流兜底）和fallback（异常兜底）
     */
    @GetMapping("/annotation")
    @SentinelResource(value = "degrade-annotation-test", 
                      blockHandler = "degradeBlockHandler",
                      fallback = "degradeFallback")
    public String annotationTest() {
        if (random.nextBoolean()) {
            throw new RuntimeException("模拟业务异常");
        }
        return "注解熔断测试 - 请求成功";
    }

    /**
     * 限流兜底方法
     * 当请求被限流/熔断时调用
     */
    public String degradeBlockHandler(BlockException e) {
        return "注解熔断测试 - 请求被限流/熔断: " + e.getClass().getSimpleName();
    }

    /**
     * 异常兜底方法
     * 当资源发生异常时调用
     */
    public String degradeFallback(Throwable e) {
        return "注解熔断测试 - 请求发生异常，执行兜底逻辑: " + e.getMessage();
    }

    /**
     * 手动模拟熔断场景
     * 强制抛出异常，用于快速触发异常比例熔断
     */
    @GetMapping("/forceException")
    public String forceException() {
        try (Entry entry = SphU.entry("degrade-exception-test")) {
            throw new RuntimeException("强制触发异常熔断");
        } catch (BlockException e) {
            return "强制异常测试 - 请求已被熔断";
        }
    }

    /**
     * 手动模拟慢调用场景
     * 强制休眠300ms，用于快速触发慢调用熔断
     */
    @GetMapping("/forceSlow")
    public String forceSlow() {
        try (Entry entry = SphU.entry("degrade-slow-test")) {
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "强制慢调用测试 - 请求成功，耗时300ms";
        } catch (BlockException e) {
            return "强制慢调用测试 - 请求已被熔断";
        }
    }

}
