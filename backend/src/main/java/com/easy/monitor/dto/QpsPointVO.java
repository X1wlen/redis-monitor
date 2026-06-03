package com.easy.monitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "QPS 趋势数据点")
public class QpsPointVO {

    @Schema(description = "时间标签", example = "14:30")
    private String time;

    @Schema(description = "该分钟请求数")
    private long count;
}
