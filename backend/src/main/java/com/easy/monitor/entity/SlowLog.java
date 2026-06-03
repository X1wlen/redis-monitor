package com.easy.monitor.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "慢接口日志")
public class SlowLog {

    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "请求路径", example = "/test/slow")
    private String path;

    @Schema(description = "HTTP 方法", example = "GET")
    private String method;

    @Schema(description = "耗时（毫秒）", example = "1500")
    private Integer duration;

    @Schema(description = "触发时阈值（毫秒）", example = "1000")
    private Integer threshold;

    @Schema(description = "记录时间")
    private LocalDateTime createTime;
}
