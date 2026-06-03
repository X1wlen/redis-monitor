package com.easy.monitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "监控看板统计")
public class MonitorStatsVO {

    @Schema(description = "总请求数（Redis 累计）")
    private long totalRequests;

    @Schema(description = "平均耗时（毫秒，基于慢日志样本）")
    private double avgDuration;

    @Schema(description = "慢接口总数")
    private long slowCount;

    @Schema(description = "今日慢接口数")
    private long todaySlowCount;
}
