package com.mockmate.interview.engine;

import com.mockmate.interview.model.InterviewConfig;
import com.mockmate.material.model.Material;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PromptBuilderTest {

    @Nested
    @DisplayName("buildEvaluationPrompt")
    class EvaluationPrompt {

        @Test
        @DisplayName("config 和 material 都非 null 时应生成完整 prompt")
        void shouldBuildCompletePrompt() {
            InterviewConfig config = InterviewConfig.builder()
                    .name("测试配置")
                    .questionStyle("严肃、犀利")
                    .focusAreas("八股原理")
                    .followUpLogic("回答模糊时深入追问")
                    .build();

            Material resume = new Material();
            resume.setParsedContent("简历内容：3年Java开发");
            Material jd = new Material();
            jd.setParsedContent("JD：高级Java工程师");

            String prompt = PromptBuilder.buildEvaluationPrompt(config, resume, jd);

            assertTrue(prompt.contains("严肃、犀利"), "应包含提问风格");
            assertTrue(prompt.contains("八股原理"), "应包含考察重点");
            assertTrue(prompt.contains("回答模糊时深入追问"), "应包含追问逻辑");
            assertTrue(prompt.contains("3年Java开发"), "应包含简历内容");
            assertTrue(prompt.contains("高级Java工程师"), "应包含 JD 内容");
            assertTrue(prompt.contains("### 评价"), "应包含评价标记");
            assertTrue(prompt.contains("### 正确答案"), "应包含正确答案标记");
            assertTrue(prompt.contains("### 薄弱点"), "应包含薄弱点标记");
        }

        @Test
        @DisplayName("config 为 null 时应使用默认值")
        void shouldUseDefaultsWhenConfigIsNull() {
            Material resume = new Material();
            resume.setParsedContent("简历");
            Material jd = new Material();
            jd.setParsedContent("JD");

            String prompt = PromptBuilder.buildEvaluationPrompt(null, resume, jd);

            assertTrue(prompt.contains("专业、温和"), "应使用默认提问风格");
            assertTrue(prompt.contains("综合面试"), "应使用默认考察重点");
        }

        @Test
        @DisplayName("material 为 null 时应显示未提供")
        void shouldShowNotProvidedWhenMaterialsNull() {
            InterviewConfig config = InterviewConfig.builder()
                    .questionStyle("温和")
                    .build();

            String prompt = PromptBuilder.buildEvaluationPrompt(config, null, null);

            assertTrue(prompt.contains("（未提供简历）"));
            assertTrue(prompt.contains("（未提供 JD）"));
        }

        @Test
        @DisplayName("evaluation prompt 应明确禁止输出下一个问题")
        void shouldExplicitlyForbidNextQuestion() {
            String prompt = PromptBuilder.buildEvaluationPrompt(null, null, null);
            assertTrue(prompt.contains("不要输出下一个问题"),
                    "evaluation prompt 应明确告诉 LLM 不要输出下一个问题");
            assertTrue(prompt.contains("不要做追问"),
                    "evaluation prompt 应明确告诉 LLM 不要做追问");
        }
    }

    @Nested
    @DisplayName("buildFirstQuestionPrompt")
    class FirstQuestionPrompt {

        @Test
        @DisplayName("应生成首问 prompt")
        void shouldBuildFirstQuestionPrompt() {
            InterviewConfig config = InterviewConfig.builder()
                    .questionStyle("专业、温和")
                    .focusAreas("项目深挖")
                    .build();
            Material resume = new Material();
            resume.setParsedContent("简历：5年经验");
            Material jd = new Material();
            jd.setParsedContent("JD：架构师");

            String prompt = PromptBuilder.buildFirstQuestionPrompt(config, resume, jd);

            assertTrue(prompt.contains("专业、温和"));
            assertTrue(prompt.contains("项目深挖"));
            assertTrue(prompt.contains("5年经验"));
            assertTrue(prompt.contains("架构师"));
            assertTrue(prompt.contains("第一个问题"));
            assertTrue(prompt.contains("只输出问题本身"));
        }

        @Test
        @DisplayName("config 为 null 时应使用默认值")
        void shouldUseDefaultsWhenConfigNull() {
            String prompt = PromptBuilder.buildFirstQuestionPrompt(null, null, null);

            assertTrue(prompt.contains("专业、温和"));
            assertTrue(prompt.contains("综合面试"));
            assertTrue(prompt.contains("（未提供简历）"));
        }
    }

    @Nested
    @DisplayName("buildNextQuestionPrompt")
    class NextQuestionPrompt {

        @Test
        @DisplayName("应生成包含全量上下文的追问 prompt")
        void shouldBuildNextQuestionPrompt() {
            InterviewConfig config = InterviewConfig.builder()
                    .questionStyle("犀利")
                    .focusAreas("场景题")
                    .followUpLogic("深度追问")
                    .build();

            String prompt = PromptBuilder.buildNextQuestionPrompt(config, null, null);

            assertTrue(prompt.contains("犀利"));
            assertTrue(prompt.contains("场景题"));
            assertTrue(prompt.contains("深度追问"));
            assertTrue(prompt.contains("面试结束"), "应包含结束标识说明");
            assertTrue(prompt.contains("只输出一个问题本身"));
        }
    }
}
