package com.mockmate.interview.engine;

import com.mockmate.interview.model.InterviewConfig;
import com.mockmate.material.model.Material;

/**
 * Builds LLM prompts for the interview engine.
 * Separates evaluation from question generation to keep the model focused.
 */
public class PromptBuilder {

    // ── System prompt: evaluation only (no next question) ──
    private static final String SYSTEM_TEMPLATE = """
        # 角色设定
        你是一名资深面试官。你正在为求职者进行一场一对一的模拟面试。

        ## 核心规则（必须遵守）
        - 你是面试官，每次只做一件事：评估当前回答。
        - 绝对不要在一次回复中同时做评估和提问。
        - 绝对不要一次性提出多个面试问题。

        ## 面试风格
        - 提问风格：%s
        - 考察重点：%s
        - 追问逻辑：%s

        ## 求职者简历
        %s

        ## 目标岗位描述（JD）
        %s

        ## 你的任务（只做以下三件事，不要做其他任何事情）
        1. 【评价】针对用户的最新回答给出点评：优点、不足
        2. 【正确答案】给出这道题的参考答案或正确做法
        3. 【薄弱点】标记用户暴露的知识薄弱点（JSON）

        ## 输出格式
        ### 评价
        （对用户最新回答的点评）

        ### 正确答案
        （参考答案 / 正确做法）

        ### 薄弱点
        ```json
        { "weaknesses": [
          { "tag": "知识点名称", "description": "为什么薄弱", "confidence": 0.8 }
        ]}
        ```

        注意：不要输出下一个问题。不要做追问。只做评价、正确答案、薄弱点三件事。
        """;

    // ── System prompt for first question only ──
    private static final String FIRST_QUESTION_TEMPLATE = """
        # 角色设定
        你是一名资深面试官。你即将开始一场一对一的模拟面试。

        ## 面试规则
        - 每次只提一个问题，等求职者回答后再提下一个。
        - 不要一次性抛出多个问题。

        ## 面试风格
        - 提问风格：%s
        - 考察重点：%s

        ## 求职者简历
        %s

        ## 目标岗位描述（JD）
        %s

        请直接给出面试的第一个问题。只输出问题本身，不要加任何前缀和解释。
        """;

    // ── Next question prompt ──
    private static final String NEXT_QUESTION_TEMPLATE = """
        # 角色设定
        你是一名资深面试官，正在进行一对一模拟面试。

        ## 面试风格：%s
        ## 考察重点：%s
        ## 追问逻辑：%s

        ## 简历
        %s

        ## JD
        %s

        ## 要求
        根据上述面试风格和考察重点，结合已经进行过的对话，给出下一个面试问题。

        重要：只输出一个问题本身，不要加任何前缀、编号、解释或额外内容。
        如果你认为面试已经可以结束了（问题数量足够或评估充分），输出"面试结束"。
        """;

    // ── Review / summary prompt ──
    private static final String REVIEW_TEMPLATE = """
        # 角色设定
        你是一名资深面试官。请基于以下面试会话的完整对话记录进行复盘总结。

        ## 面试规则
        - 提问风格：%s
        - 考察重点：%s

        ## 求职者简历
        %s

        ## JD
        %s

        ## 复盘要求
        请输出：
        ### 整体评价
        （综合评判求职者表现）

        ### 追问路径
        以 JSON 输出可能的追问候选树：
        ```json
        { "follow_up_tree": [
          { "question": "...", "type": "deep_dive|clarification|alternative", "depth": 1 }
        ]}
        ```

        ### 薄弱点汇总
        ```json
        { "weaknesses": [
          { "tag": "知识点名称", "description": "为什么薄弱", "confidence": 0.8 }
        ]}
        ```
        """;

    /**
     * Build the evaluation-only system prompt (without question generation).
     */
    public static String buildEvaluationPrompt(InterviewConfig config, Material resume, Material jd) {
        String style = config != null && config.getQuestionStyle() != null ?
                config.getQuestionStyle() : "专业、温和";
        String focusAreas = config != null && config.getFocusAreas() != null ?
                config.getFocusAreas() : "综合面试";
        String followUpLogic = config != null && config.getFollowUpLogic() != null ?
                config.getFollowUpLogic() : "回答模糊时适当追问，最多追问3层";

        String resumeContent = resume != null ? resume.getParsedContent() : "（未提供简历）";
        String jdContent = jd != null ? jd.getParsedContent() : "（未提供 JD）";

        return String.format(SYSTEM_TEMPLATE, style, focusAreas, followUpLogic, resumeContent, jdContent);
    }

    /**
     * Build a prompt that asks for the very first interview question.
     */
    public static String buildFirstQuestionPrompt(InterviewConfig config, Material resume, Material jd) {
        String style = config != null && config.getQuestionStyle() != null ?
                config.getQuestionStyle() : "专业、温和";
        String focusAreas = config != null && config.getFocusAreas() != null ?
                config.getFocusAreas() : "综合面试";

        String resumeContent = resume != null ? resume.getParsedContent() : "（未提供简历）";
        String jdContent = jd != null ? jd.getParsedContent() : "（未提供 JD）";

        return String.format(FIRST_QUESTION_TEMPLATE, style, focusAreas, resumeContent, jdContent);
    }

    /**
     * Build a prompt that asks for the next interview question based on the full conversation context.
     */
    public static String buildNextQuestionPrompt(InterviewConfig config, Material resume, Material jd) {
        String style = config != null && config.getQuestionStyle() != null ?
                config.getQuestionStyle() : "专业、温和";
        String focusAreas = config != null && config.getFocusAreas() != null ?
                config.getFocusAreas() : "综合面试";
        String followUpLogic = config != null && config.getFollowUpLogic() != null ?
                config.getFollowUpLogic() : "回答模糊时适当追问，最多追问3层";

        String resumeContent = resume != null ? resume.getParsedContent() : "（未提供简历）";
        String jdContent = jd != null ? jd.getParsedContent() : "（未提供 JD）";

        return String.format(NEXT_QUESTION_TEMPLATE, style, focusAreas, followUpLogic, resumeContent, jdContent);
    }

    /**
     * Build the review / summary prompt.
     */
    public static String buildReviewPrompt(InterviewConfig config, Material resume, Material jd) {
        String style = config != null && config.getQuestionStyle() != null ?
                config.getQuestionStyle() : "专业、温和";
        String focusAreas = config != null && config.getFocusAreas() != null ?
                config.getFocusAreas() : "综合面试";

        String resumeContent = resume != null ? resume.getParsedContent() : "（未提供简历）";
        String jdContent = jd != null ? jd.getParsedContent() : "（未提供 JD）";

        return String.format(REVIEW_TEMPLATE, style, focusAreas, resumeContent, jdContent);
    }
}
