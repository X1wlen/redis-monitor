package com.easy.monitor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "历史消息项")
public class ChatMessageDto {

    @Schema(description = "角色：user / assistant / system", example = "user", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "角色不能为空")
    @Pattern(regexp = "user|assistant|system", message = "角色只能是 user、assistant 或 system")
    private String role;

    @Schema(description = "消息内容", example = "你好", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "消息内容不能为空")
    @Size(max = 4000, message = "单条历史消息长度不能超过4000")
    private String content;
}
