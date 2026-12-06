package com.petshop.ai.dto;

import lombok.Data;

import java.util.List;

@Data
public class AiChatResponse {

    private String sessionId;
    private String answer;
    private String source;
    private List<String> suggestions;

    public AiChatResponse(String sessionId, String answer, String source, List<String> suggestions) {
        this.sessionId = sessionId;
        this.answer = answer;
        this.source = source;
        this.suggestions = suggestions;
    }
}
