package com.easy.monitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "AI 聊天请求")
public class ChatRequest {

    @Schema(description = "用户当前消息", example = "请分析一下最近的慢接口", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "消息不能为空")
    @Size(max = 2000, message = "消息长度不能超过2000")
    private String message;

    @Schema(description = "历史对话记录，可选")
    @Valid
    @Size(max = 50, message = "历史消息条数不能超过50")
    private List<ChatMessageDto> history;
}
