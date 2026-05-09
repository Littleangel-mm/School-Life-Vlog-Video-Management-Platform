package com.example.sp.Service;

import java.util.List;
import java.util.Map;

public interface AiService {
    String chat(List<Map<String, String>> messages, String model, Double temperature, Integer maxTokens, Double topP, Integer presencePenalty, Integer frequencyPenalty, Boolean stream);
}