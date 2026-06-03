package com.easy.monitor.controller;

import com.easy.monitor.common.Result;
import com.easy.monitor.service.AiAnalyzeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI 慢接口分析", description = "调用 DeepSeek 分析慢接口并给出优化建议")
@RestController
@RequestMapping("/ai")
public class AIAnalyzeController {

    private final AiAnalyzeService aiAnalyzeService;

    public AIAnalyzeController(AiAnalyzeService aiAnalyzeService) {
        this.aiAnalyzeService = aiAnalyzeService;
    }

    @Operation(summary = "分析慢接口", description = "分析指定 ID 的慢日志；不传 id 则分析最近一条")
    @GetMapping("/analyze/slow")
    public Result<String> analyzeSlow(
            @Parameter(description = "慢日志 ID，可选")
            @RequestParam(required = false) Long id) {
        return Result.success(aiAnalyzeService.analyzeSlowLog(id));
    }
}
