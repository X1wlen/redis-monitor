package com.easy.monitor.service;

import com.easy.monitor.ai.SpringAiChatService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final SpringAiChatService springAiChatService;

    public AiService(SpringAiChatService springAiChatService) {
        this.springAiChatService = springAiChatService;
    }

    public String chat(String userMessage, List<Map<String, String>> history) {
        return springAiChatService.chat(userMessage, history);
    }
}
