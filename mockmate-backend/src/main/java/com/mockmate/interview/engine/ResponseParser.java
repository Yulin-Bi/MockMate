package com.mockmate.interview.engine;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmate.interview.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Parses AI responses to extract evaluation, correct answer, follow-up tree, and weaknesses.
 */
@Component
@Slf4j
public class ResponseParser {

    private final ObjectMapper objectMapper;

    public ResponseParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Parse the AI's full response text into structured parts.
     */
    public ParsedResponse parse(String fullResponse) {
        ParsedResponse result = new ParsedResponse();

        // Parse evaluation section
        int evalStart = fullResponse.indexOf("### 评价");
        int correctStart = fullResponse.indexOf("### 正确答案");
        int followUpStart = fullResponse.indexOf("### 追问路径");
        int weaknessStart = fullResponse.indexOf("### 薄弱点");
        int nextQStart = fullResponse.indexOf("### 下一个问题");

        if (evalStart >= 0 && correctStart > evalStart) {
            result.setEvaluation(fullResponse.substring(evalStart + 7, correctStart).trim());
        }

        if (correctStart >= 0 && followUpStart > correctStart) {
            result.setCorrectAnswer(fullResponse.substring(correctStart + 9, followUpStart).trim());
        }

        // Parse JSON blocks from follow-up tree and weaknesses
        result.setFollowUpTree(extractJsonBlock(fullResponse, "```json", "```"));
        result.setWeaknessesRaw(extractJsonBlock(fullResponse,
                fullResponse.indexOf("```json", weaknessStart > 0 ? weaknessStart : 0) >= 0 ?
                        "```json" : "```json",
                "```"));

        // Extract next question
        if (nextQStart >= 0) {
            String nextQ = fullResponse.substring(nextQStart + 10).trim();
            if (!nextQ.contains("面试结束")) {
                result.setNextQuestion(nextQ);
            }
        }

        return result;
    }

    /**
     * Parse the follow-up tree JSON into list of prompt tree nodes.
     */
    @SuppressWarnings("unchecked")
    public List<InterviewPromptTree> parsePromptTree(Long sessionId, int round, String json) {
        List<InterviewPromptTree> nodes = new ArrayList<>();
        if (json == null || json.isBlank()) return nodes;

        try {
            Map<String, Object> root = objectMapper.readValue(json, Map.class);
            List<Map<String, Object>> tree = (List<Map<String, Object>>) root.get("follow_up_tree");
            if (tree != null) {
                for (Map<String, Object> node : tree) {
                    InterviewSession sessionRef = new InterviewSession();
                    sessionRef.setId(sessionId);
                    InterviewPromptTree pt = InterviewPromptTree.builder()
                            .session(sessionRef)
                            .round(round)
                            .depth(1)
                            .question((String) node.get("question"))
                            .questionType((String) node.get("type"))
                            .build();
                    nodes.add(pt);
                }
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse follow-up tree JSON: {}", e.getMessage());
        }
        return nodes;
    }

    /**
     * Parse weakness tags from JSON.
     */
    @SuppressWarnings("unchecked")
    public List<InterviewWeakness> parseWeaknesses(Long sessionId, int round, String json) {
        List<InterviewWeakness> weaknesses = new ArrayList<>();
        if (json == null || json.isBlank()) return weaknesses;

        try {
            Map<String, Object> root = objectMapper.readValue(json, Map.class);
            List<Map<String, Object>> list = (List<Map<String, Object>>) root.get("weaknesses");
            if (list != null) {
                for (Map<String, Object> w : list) {
                    InterviewSession sessionRef = new InterviewSession();
                    sessionRef.setId(sessionId);
                    InterviewWeakness iw = InterviewWeakness.builder()
                            .session(sessionRef)
                            .tag((String) w.get("tag"))
                            .description((String) w.get("description"))
                            .roundDetected(round)
                            .confidence(w.get("confidence") instanceof Double ?
                                    (Double) w.get("confidence") :
                                    w.get("confidence") instanceof Integer ?
                                            ((Integer) w.get("confidence")).doubleValue() : 0.5)
                            .build();
                    weaknesses.add(iw);
                }
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse weaknesses JSON: {}", e.getMessage());
        }
        return weaknesses;
    }

    private String extractJsonBlock(String text, String startMarker, String endMarker) {
        int start = text.indexOf(startMarker);
        if (start < 0) return null;
        start += startMarker.length();
        int end = text.indexOf(endMarker, start);
        if (end < 0) return text.substring(start).trim();
        return text.substring(start, end).trim();
    }

    @lombok.Data
    public static class ParsedResponse {
        private String evaluation;
        private String correctAnswer;
        private String followUpTree;
        private String weaknessesRaw;
        private String nextQuestion;
        private boolean ended = false;
    }
}
