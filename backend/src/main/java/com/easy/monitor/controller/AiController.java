package com.easy.monitor.controller;

import com.easy.monitor.common.Result;
import com.easy.monitor.dto.ChatMessageDto;
import com.easy.monitor.dto.ChatRequest;
import com.easy.monitor.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Tag(name = "AI 智能客服", description = "接入 DeepSeek 大模型的智能运维问答接口")
@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @Operation(summary = "AI 对话", description = "发送用户消息及可选的历史上下文，返回 AI 运维助手回复")
    @PostMapping("/chat")
    public Result<String> chat(@Valid @RequestBody ChatRequest request) {
        List<Map<String, String>> history = null;
        if (request.getHistory() != null && !request.getHistory().isEmpty()) {
            history = request.getHistory().stream()
                    .map(this::toHistoryMap)
                    .collect(Collectors.toList());
        }
        String response = aiService.chat(request.getMessage(), history);
        return Result.success(response);
    }

    @Operation(summary = "健康检查", description = "检查 AI 服务是否正常运行，供前端展示在线状态")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("AI服务正常");
    }

    private Map<String, String> toHistoryMap(ChatMessageDto message) {
        return Map.of(
                "role", message.getRole(),
                "content", message.getContent()
        );
    }
}
