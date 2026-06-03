package com.easy.monitor.controller;

import com.easy.monitor.common.Result;
import com.easy.monitor.dto.MonitorStatsVO;
import com.easy.monitor.dto.QpsPointVO;
import com.easy.monitor.entity.SlowLog;
import com.easy.monitor.service.ConfigService;
import com.easy.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "监控管理", description = "慢接口阈值、慢日志、看板统计与 QPS 趋势")
@Validated
@RestController
@RequestMapping("/monitor")
public class MonitorController {

    private final MonitorService monitorService;
    private final ConfigService configService;

    public MonitorController(MonitorService monitorService, ConfigService configService) {
        this.monitorService = monitorService;
        this.configService = configService;
    }

    @Operation(summary = "监控看板统计", description = "总请求数、平均耗时、慢接口数量")
    @GetMapping("/stats")
    public Result<MonitorStatsVO> getStats() {
        return Result.success(monitorService.getStats());
    }

    @Operation(summary = "QPS 趋势", description = "最近 N 分钟每分钟请求数，默认 60 分钟")
    @GetMapping("/qps/trend")
    public Result<List<QpsPointVO>> getQpsTrend(
            @Parameter(description = "分钟数，1-120")
            @RequestParam(defaultValue = "60") @Min(1) @Max(120) int minutes) {
        return Result.success(monitorService.getQpsTrend(minutes));
    }

    @Operation(summary = "获取慢接口阈值", description = "查询当前慢接口判定阈值（单位：毫秒）")
    @GetMapping("/threshold")
    public Result<Map<String, Object>> getThreshold() {
        Map<String, Object> result = new HashMap<>();
        result.put("currentThreshold", configService.getSlowThreshold());
        result.put("unit", "毫秒");
        return Result.success(result);
    }

    @Operation(summary = "更新慢接口阈值", description = "动态修改慢接口判定阈值，取值范围 1～300000 毫秒")
    @GetMapping("/threshold/update")
    public Result<Map<String, Object>> updateThreshold(
            @Parameter(description = "慢接口阈值（毫秒）", required = true, example = "1000")
            @RequestParam @Min(value = 1, message = "阈值最小为1毫秒") @Max(value = 300000, message = "阈值最大为300000毫秒") int threshold) {
        configService.updateSlowThreshold(threshold);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "阈值已更新");
        result.put("newThreshold", configService.getSlowThreshold());
        return Result.success(result);
    }

    @Operation(summary = "查询慢日志 Top10", description = "获取最近 10 条慢接口记录")
    @GetMapping("/slow-logs")
    public Result<List<SlowLog>> getSlowLogs() {
        return Result.success(monitorService.listSlowLogs(null, null, null, 10));
    }

    @Operation(summary = "慢日志列表（筛选）", description = "支持路径模糊搜索与时间范围筛选")
    @GetMapping("/slow-logs/search")
    public Result<List<SlowLog>> searchSlowLogs(
            @Parameter(description = "路径关键词")
            @RequestParam(required = false) String path,
            @Parameter(description = "开始时间")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @Parameter(description = "结束时间")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @Parameter(description = "返回条数上限")
            @RequestParam(required = false) @Min(1) @Max(200) Integer limit) {
        return Result.success(monitorService.listSlowLogs(path, startTime, endTime, limit));
    }
}
