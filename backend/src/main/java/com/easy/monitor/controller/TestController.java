package com.easy.monitor.controller;

import com.easy.monitor.common.Result;
import com.easy.monitor.entity.SlowLog;
import com.easy.monitor.mapper.SlowLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "测试接口", description = "用于验证监控切面、慢接口记录与 QPS 统计的测试端点")
@RestController
@RequestMapping("/test")
public class TestController {

    private final SlowLogMapper slowLogMapper;

    public TestController(SlowLogMapper slowLogMapper) {
        this.slowLogMapper = slowLogMapper;
    }

    @Operation(summary = "快速接口", description = "模拟正常响应的快速接口")
    @GetMapping("/fast")
    public Result<String> fast() {
        return Result.success("ok");
    }

    @Operation(summary = "慢接口", description = "模拟耗时约 1.5 秒的慢接口，用于触发慢日志")
    @GetMapping("/slow")
    public Result<String> slow() throws InterruptedException {
        Thread.sleep(1500);
        return Result.success("slow ok");
    }

    @Operation(summary = "查询慢日志（测试）", description = "测试用，返回最近 10 条慢日志")
    @GetMapping("/logs")
    public Result<List<SlowLog>> logs() {
        return Result.success(slowLogMapper.findTop10());
    }
}
