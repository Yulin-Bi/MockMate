package com.mockmate.interview.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmate.interview.engine.ResponseParser.ParsedResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResponseParserTest {

    private ResponseParser parser;

    @BeforeEach
    void setUp() {
        parser = new ResponseParser(new ObjectMapper());
    }

    @Nested
    @DisplayName("Evaluation prompt format: ### 评价 / ### 正确答案 / ### 薄弱点")
    class EvaluationFormat {

        @Test
        @DisplayName("应该正确提取评价、正确答案和薄弱点 JSON")
        void shouldParseAllSections() {
            String response = """
                ### 评价
                回答逻辑清晰，但对线程池参数理解不够深入，核心线程数和最大线程数的区别没有说清楚。

                ### 正确答案
                核心线程数（corePoolSize）是线程池常驻线程数，即使空闲也不会回收（除非设置 allowCoreThreadTimeOut）。
                最大线程数是线程池能容纳的最大线程数量。当队列满后，会创建新线程直到达到最大线程数。

                ### 薄弱点
                ```json
                { "weaknesses": [
                  { "tag": "Java线程池", "description": "对核心线程数和最大线程数的区别不清楚", "confidence": 0.9 },
                  { "tag": "并发编程", "description": "线程池拒绝策略未提及", "confidence": 0.7 }
                ]}
                ```
                """;

            ParsedResponse result = parser.parse(response);

            assertNotNull(result.getEvaluation(), "评价不应为空");
            assertTrue(result.getEvaluation().contains("线程池参数理解不够深入"));

            assertNotNull(result.getCorrectAnswer(), "正确答案不应为空");
            assertTrue(result.getCorrectAnswer().contains("corePoolSize"));
            assertTrue(result.getCorrectAnswer().contains("最大线程数"));

            assertNotNull(result.getWeaknessesRaw(), "薄弱点 JSON 不应为空");
            assertTrue(result.getWeaknessesRaw().contains("Java线程池"));
            assertTrue(result.getWeaknessesRaw().contains("并发编程"));
        }

        @Test
        @DisplayName("只有评价和正确答案、没有薄弱点时也能正常解析")
        void shouldParseEvaluationAndCorrectAnswerWithoutWeakness() {
            String response = """
                ### 评价
                回答得很好。

                ### 正确答案
                正确答案是：使用 volatile 保证可见性。
                """;

            ParsedResponse result = parser.parse(response);

            assertTrue(result.getEvaluation().contains("回答得很好"));
            assertTrue(result.getCorrectAnswer().contains("volatile"));
            assertNull(result.getWeaknessesRaw(), "没有薄弱点时应为 null");
        }

        @Test
        @DisplayName("空白或空的薄弱点 JSON 应该被正确处理")
        void shouldHandleEmptyWeaknessBlock() {
            String response = """
                ### 评价
                不错。

                ### 正确答案
                答案是 X。

                ### 薄弱点
                ```json
                { "weaknesses": [] }
                ```
                """;

            ParsedResponse result = parser.parse(response);

            assertNotNull(result.getWeaknessesRaw());
            assertTrue(result.getWeaknessesRaw().contains("weaknesses"));
        }
    }

    @Nested
    @DisplayName("边界情况和容错性")
    class EdgeCases {

        @Test
        @DisplayName("空字符串不应抛异常")
        void shouldHandleEmptyString() {
            ParsedResponse result = parser.parse("");
            assertNull(result.getEvaluation());
            assertNull(result.getCorrectAnswer());
            assertNull(result.getWeaknessesRaw());
        }

        @Test
        @DisplayName("随机文本不应抛异常")
        void shouldHandleRandomText() {
            ParsedResponse result = parser.parse("这是普通文本，没有标记。");
            assertNull(result.getEvaluation());
            assertNull(result.getCorrectAnswer());
        }

        @Test
        @DisplayName("只有评价没有其他部分也应正常解析")
        void shouldParseEvaluationOnly() {
            String response = """
                ### 评价
                这是一个简单的评价。
                """;

            ParsedResponse result = parser.parse(response);

            assertTrue(result.getEvaluation().contains("简单的评价"));
            assertNull(result.getCorrectAnswer());
            assertNull(result.getWeaknessesRaw());
        }

        @Test
        @DisplayName("JSON 中薄弱点为 null 时不应崩溃")
        void shouldHandleNullWeaknessTagsInJSON() {
            String json = """
                { "weaknesses": [
                  { "tag": null, "description": null, "confidence": 0.5 }
                ]}
                """;

            var weaknesses = parser.parseWeaknesses(1L, 1, json);
            assertEquals(1, weaknesses.size());
        }

        @Test
        @DisplayName("不合法的 JSON 不应抛异常")
        void shouldHandleInvalidJSON() {
            var weaknesses = parser.parseWeaknesses(1L, 1, "这不是 JSON");
            assertTrue(weaknesses.isEmpty());
        }
    }

    @Nested
    @DisplayName("parseWeaknesses 方法")
    class ParseWeaknesses {

        @Test
        @DisplayName("应该正确解析薄弱点列表")
        void shouldParseWeaknessList() {
            String json = """
                { "weaknesses": [
                  { "tag": "Java集合", "description": "对HashMap底层不熟", "confidence": 0.8 },
                  { "tag": "设计模式", "description": "单例模式写法有误", "confidence": 0.6 }
                ]}
                """;

            var weaknesses = parser.parseWeaknesses(1L, 3, json);

            assertEquals(2, weaknesses.size());
            assertEquals("Java集合", weaknesses.get(0).getTag());
            assertEquals(3, weaknesses.get(0).getRoundDetected());
            assertEquals(0.8, weaknesses.get(0).getConfidence(), 0.001);
            assertEquals("设计模式", weaknesses.get(1).getTag());
            assertEquals(0.6, weaknesses.get(1).getConfidence(), 0.001);
        }

        @Test
        @DisplayName("空 JSON 或 null 应返回空列表")
        void shouldReturnEmptyListForNullOrBlank() {
            assertTrue(parser.parseWeaknesses(1L, 1, null).isEmpty());
            assertTrue(parser.parseWeaknesses(1L, 1, "").isEmpty());
            assertTrue(parser.parseWeaknesses(1L, 1, "   ").isEmpty());
        }

        @Test
        @DisplayName("置信度为整数时应转为 double")
        void shouldConvertIntegerConfidence() {
            String json = """
                { "weaknesses": [
                  { "tag": "JVM", "description": "GC 原理模糊", "confidence": 1 }
                ]}
                """;

            var weaknesses = parser.parseWeaknesses(1L, 2, json);
            assertEquals(1.0, weaknesses.get(0).getConfidence(), 0.001);
        }
    }
}
