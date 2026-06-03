package com.easy.monitor.service;

import com.easy.monitor.ai.SpringAiChatService;
import com.easy.monitor.entity.SlowLog;
import com.easy.monitor.exception.BusinessException;
import com.easy.monitor.mapper.SlowLogMapper;
import org.springframework.stereotype.Service;

@Service
public class AiAnalyzeService {

    private static final String SYSTEM_PROMPT = """
            你是一名资深 Java 后端与运维专家。请根据慢接口监控数据，从以下维度给出简洁、可落地的优化建议：
            1. 可能原因分析
            2. SQL/缓存/锁等排查方向
            3. 代码与架构优化建议
            4. 监控与告警建议
            回答使用中文，条理清晰，控制在 500 字以内。""";

    private final SlowLogMapper slowLogMapper;
    private final SpringAiChatService springAiChatService;

    public AiAnalyzeService(SlowLogMapper slowLogMapper, SpringAiChatService springAiChatService) {
        this.slowLogMapper = slowLogMapper;
        this.springAiChatService = springAiChatService;
    }

    public String analyzeSlowLog(Long id) {
        SlowLog slowLog = id == null ? slowLogMapper.findLatest() : slowLogMapper.findById(id);
        if (slowLog == null) {
            throw new BusinessException(404, "暂无慢接口记录可供分析");
        }

        String userPrompt = String.format("""
                请分析以下慢接口并给出优化建议：
                - 请求路径: %s
                - HTTP 方法: %s
                - 实际耗时: %d ms
                - 触发阈值: %d ms
                - 记录时间: %s
                """,
                slowLog.getPath(),
                slowLog.getMethod(),
                slowLog.getDuration(),
                slowLog.getThreshold(),
                slowLog.getCreateTime());

        return springAiChatService.chat(SYSTEM_PROMPT, userPrompt);
    }
}
