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
     * Supports two prompt output formats:
     *   (a) Evaluation:  ### 评价 / ### 正确答案 / ### 薄弱点
     *   (b) Review:      ### 整体评价 / ### 追问路径 / ### 薄弱点汇总
     */
    public ParsedResponse parse(String fullResponse) {
        ParsedResponse result = new ParsedResponse();

        // Normalize section markers
        int evalStart = indexOfSection(fullResponse, "### 评价", "### 整体评价");
        int correctStart = fullResponse.indexOf("### 正确答案");
        int followUpStart = fullResponse.indexOf("### 追问路径");
        int weaknessStart = indexOfSection(fullResponse, "### 薄弱点", "### 薄弱点汇总");
        int nextQStart = fullResponse.indexOf("### 下一个问题");

        // ── Evaluation ──
        // End boundary: next section after "### 评价" (正确答案 > 追问路径 > 薄弱点 > text end)
        int evalEnd = firstNonNegative(correctStart, followUpStart, weaknessStart, nextQStart, fullResponse.length());
        if (evalStart >= 0 && evalEnd > evalStart) {
            result.setEvaluation(fullResponse.substring(
                    fullResponse.indexOf('\n', evalStart) + 1, evalEnd).trim());
        }

        // ── Correct answer ──
        // End boundary: next section after "### 正确答案"
        int correctEnd = firstNonNegative(followUpStart, weaknessStart, nextQStart, fullResponse.length());
        if (correctStart >= 0 && correctEnd > correctStart) {
            result.setCorrectAnswer(fullResponse.substring(
                    fullResponse.indexOf('\n', correctStart) + 1, correctEnd).trim());
        }

        // ── Follow-up tree JSON (search only from "### 追问路径" onwards) ──
        if (followUpStart >= 0) {
            result.setFollowUpTree(extractJsonBlock(
                    fullResponse.substring(followUpStart), "```json", "```"));
        }

        // ── Weaknesses JSON (search only from "### 薄弱点" onwards) ──
        if (weaknessStart >= 0) {
            result.setWeaknessesRaw(extractJsonBlock(
                    fullResponse.substring(weaknessStart), "```json", "```"));
        }

        // ── Next question ──
        if (nextQStart >= 0) {
            String nextQ = fullResponse.substring(nextQStart + 10).trim();
            if (!nextQ.contains("面试结束")) {
                result.setNextQuestion(nextQ);
            }
        }

        return result;
    }

    /** Return index of the first found section marker; -1 if none found. */
    private int indexOfSection(String text, String... markers) {
        for (String marker : markers) {
            int idx = text.indexOf(marker);
            if (idx >= 0) return idx;
        }
        return -1;
    }

    /** Return the smallest positive value from the given candidates. */
    private int firstNonNegative(int... candidates) {
        int min = Integer.MAX_VALUE;
        for (int c : candidates) {
            if (c >= 0 && c < min) min = c;
        }
        return min == Integer.MAX_VALUE ? -1 : min;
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
