package com.easy.monitor.ai;

import com.easy.monitor.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AI 聊天服务（基于 Spring AI Alibaba）
 * <p>
 * 为"AI 智能客服"和"AI 慢接口分析"两个模块提供统一的模型调用能力。
 * 底层通过 Spring AI 的 {@link ChatModel} 接入 DashScope 大模型。
 */
@Slf4j
@Service
public class SpringAiChatService {

    private static final String OPS_ASSISTANT_SYSTEM = """
            你是一个智能运维助手，擅长分析系统监控数据、慢接口问题、QPS告警等运维相关话题。
            请用专业但易懂的中文回答用户的问题。""";

    private final ChatModel chatModel;

    public SpringAiChatService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * AI 智能客服对话（支持多轮历史上下文）
     *
     * @param userMessage 用户当前消息
     * @param history     历史对话记录（role: user/assistant）
     * @return AI 回复内容
     */
    public String chat(String userMessage, List<Map<String, String>> history) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(OPS_ASSISTANT_SYSTEM));
        appendHistoryMessages(messages, history);
        messages.add(new UserMessage(userMessage));

        log.info("AI 请求 [智能客服], messages={}", messages.size());
        return doChat(messages, "智能客服");
    }

    /**
     * AI 分析（自定义 system prompt + user prompt）
     *
     * @param systemPrompt 系统提示词（定义 AI 角色与分析维度）
     * @param userPrompt   用户提示词（待分析的具体数据）
     * @return AI 分析结果
     */
    public String chat(String systemPrompt, String userPrompt) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));
        messages.add(new UserMessage(userPrompt));

        log.info("AI 请求 [慢接口分析], messages={}", messages.size());
        return doChat(messages, "慢接口分析");
    }

    /**
     * 统一调用 ChatModel 并处理响应
     */
    private String doChat(List<Message> messages, String scene) {
        try {
            ChatResponse response = chatModel.call(new Prompt(messages));
            List<Generation> generations = response.getResults();
            if (generations == null || generations.isEmpty()) {
                throw new BusinessException("AI 返回内容为空");
            }
            Generation gen = generations.get(0);
            Message output = gen.getOutput();
            String content = output.getText();

            if (content == null || content.isEmpty()) {
                throw new BusinessException("AI 返回内容为空");
            }

            log.info("AI 响应 [{}], 长度={}", scene, content.length());
            return content;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("AI 调用失败 [{}]", scene, e);
            throw new BusinessException("AI 服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 将前端传来的历史对话转为 Spring AI Message 列表
     */
    private void appendHistoryMessages(List<Message> messages, List<Map<String, String>> history) {
        if (history == null || history.isEmpty()) {
            return;
        }
        for (Map<String, String> item : history) {
            if (item == null) {
                continue;
            }
            String role = item.get("role");
            String content = item.get("content");
            if (content == null || content.isEmpty()) {
                continue;
            }
            if ("user".equals(role)) {
                messages.add(new UserMessage(content));
            } else if ("assistant".equals(role)) {
                messages.add(new AssistantMessage(content));
            }
        }
    }
}
