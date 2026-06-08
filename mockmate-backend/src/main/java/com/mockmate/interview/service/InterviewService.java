package com.mockmate.interview.service;

import com.mockmate.interview.dto.*;
import com.mockmate.interview.engine.PromptBuilder;
import com.mockmate.interview.engine.ResponseParser;
import com.mockmate.interview.engine.ResponseParser.ParsedResponse;
import com.mockmate.interview.model.*;
import com.mockmate.interview.repository.*;
import com.mockmate.llm.LlmService;
import com.mockmate.llm.dto.ChatRequest;
import com.mockmate.material.model.Material;
import com.mockmate.material.repository.MaterialRepository;
import com.mockmate.material.service.MaterialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InterviewService {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewMessageRepository messageRepository;
    private final InterviewEvaluationRepository evaluationRepository;
    private final InterviewWeaknessRepository weaknessRepository;
    private final InterviewPromptTreeRepository promptTreeRepository;
    private final InterviewConfigRepository configRepository;
    private final MaterialRepository materialRepository;
    private final MaterialService materialService;
    private final LlmService llmService;
    private final ResponseParser responseParser;

    @Transactional
    public InterviewSessionResponse startInterview(InterviewStartRequest request) {
        InterviewConfig config = loadConfig(request.getConfigId());
        Material resume = loadMaterialContent(request.getResumeMaterialId());
        Material jd = loadMaterialContent(request.getJdMaterialId());

        InterviewSession session = new InterviewSession();
        session.setConfig(config);
        session.setResumeMaterial(resume);
        session.setJdMaterial(jd);
        session.setStatus("IN_PROGRESS");
        session.setStartedAt(LocalDateTime.now());
        session.setTotalQuestions(0);
        session = sessionRepository.save(session);

        // First question: dedicated prompt asking for exactly one question
        String systemPrompt = PromptBuilder.buildFirstQuestionPrompt(config, resume, jd);
        String firstQuestion = callLlmForQuestion(systemPrompt, "请开始面试");

        InterviewMessage aiMsg = new InterviewMessage();
        aiMsg.setSession(session);
        aiMsg.setRound(1);
        aiMsg.setRole("AI");
        aiMsg.setType("QUESTION");
        aiMsg.setContent(firstQuestion);
        messageRepository.save(aiMsg);

        session.setTotalQuestions(1);
        sessionRepository.save(session);

        return InterviewSessionResponse.builder()
                .sessionId(session.getId())
                .status(session.getStatus())
                .currentRound(1)
                .totalQuestions(1)
                .lastQuestion(firstQuestion)
                .createdAt(session.getCreatedAt())
                .build();
    }

    @Transactional
    public InterviewSessionResponse submitAnswer(Long sessionId, InterviewAnswerRequest request) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("面试会话不存在"));

        if (!"IN_PROGRESS".equals(session.getStatus())) {
            throw new IllegalArgumentException("面试已结束");
        }

        int round = session.getTotalQuestions();

        // Save user answer
        InterviewMessage userMsg = new InterviewMessage();
        userMsg.setSession(session);
        userMsg.setRound(round);
        userMsg.setRole("USER");
        userMsg.setType("ANSWER");
        userMsg.setContent(request.getAnswer());
        messageRepository.save(userMsg);

        // ── Step 1: evaluate the answer (NO next question in this call) ──
        List<InterviewMessage> history = messageRepository.findBySessionIdOrderByRoundAsc(sessionId);
        InterviewConfig config = session.getConfig();
        Material resume = loadMaterialContentFromSession(session.getResumeMaterial());
        Material jd = loadMaterialContentFromSession(session.getJdMaterial());

        String evalSystemPrompt = PromptBuilder.buildEvaluationPrompt(config, resume, jd);
        String evaluationResult = callLlmWithHistory(evalSystemPrompt, history);

        ParsedResponse parsed = responseParser.parse(evaluationResult);

        // Persist evaluation
        InterviewEvaluation evaluation = new InterviewEvaluation();
        evaluation.setSession(session);
        evaluation.setRound(round);
        evaluation.setUserAnswer(request.getAnswer());
        evaluation.setEvaluation(parsed.getEvaluation());
        evaluation.setCorrectAnswer(parsed.getCorrectAnswer());
        evaluation.setWeaknessTags(parsed.getWeaknessesRaw());
        evaluationRepository.save(evaluation);

        // Persist weaknesses
        List<InterviewWeakness> weaknesses = responseParser.parseWeaknesses(sessionId, round, parsed.getWeaknessesRaw());
        if (!weaknesses.isEmpty()) {
            weaknessRepository.saveAll(weaknesses);
        }

        // Save evaluation + correct answer as AI messages (shown to user)
        if (parsed.getEvaluation() != null) {
            InterviewMessage evalMsg = new InterviewMessage();
            evalMsg.setSession(session);
            evalMsg.setRound(round);
            evalMsg.setRole("AI");
            evalMsg.setType("EVALUATION");
            evalMsg.setContent("【评价】\n" + parsed.getEvaluation());
            messageRepository.save(evalMsg);
        }
        if (parsed.getCorrectAnswer() != null) {
            InterviewMessage correctMsg = new InterviewMessage();
            correctMsg.setSession(session);
            correctMsg.setRound(round);
            correctMsg.setRole("AI");
            correctMsg.setType("EVALUATION");
            correctMsg.setContent("【正确答案】\n" + parsed.getCorrectAnswer());
            messageRepository.save(correctMsg);
        }

        // ── Step 2: generate the next single question (separate LLM call) ──
        history = messageRepository.findBySessionIdOrderByRoundAsc(sessionId);
        String nextQSystemPrompt = PromptBuilder.buildNextQuestionPrompt(config, resume, jd);
        String nextQuestionRaw = callLlmWithHistory(nextQSystemPrompt, history);

        boolean ended = nextQuestionRaw == null
                || nextQuestionRaw.isBlank()
                || nextQuestionRaw.contains("面试结束");

        if (ended) {
            session.setStatus("COMPLETED");
            session.setEndedAt(LocalDateTime.now());
            sessionRepository.save(session);

            return InterviewSessionResponse.builder()
                    .sessionId(sessionId)
                    .status("COMPLETED")
                    .currentRound(round)
                    .totalQuestions(session.getTotalQuestions())
                    .evaluation(parsed.getEvaluation())
                    .correctAnswer(parsed.getCorrectAnswer())
                    .createdAt(session.getCreatedAt())
                    .build();
        }

        // Save next question
        InterviewMessage nextQMsg = new InterviewMessage();
        nextQMsg.setSession(session);
        nextQMsg.setRound(round + 1);
        nextQMsg.setRole("AI");
        nextQMsg.setType("QUESTION");
        nextQMsg.setContent(nextQuestionRaw);
        messageRepository.save(nextQMsg);

        session.setTotalQuestions(round + 1);
        sessionRepository.save(session);

        return InterviewSessionResponse.builder()
                .sessionId(sessionId)
                .status("IN_PROGRESS")
                .currentRound(round + 1)
                .totalQuestions(round + 1)
                .lastQuestion(nextQuestionRaw)
                .evaluation(parsed.getEvaluation())
                .correctAnswer(parsed.getCorrectAnswer())
                .createdAt(session.getCreatedAt())
                .build();
    }

    @Transactional
    public void endInterview(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("面试会话不存在"));
        session.setStatus("COMPLETED");
        session.setEndedAt(LocalDateTime.now());
        sessionRepository.save(session);
    }

    @Transactional
    public void deleteSession(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("面试会话不存在"));

        // 按外键依赖顺序清理：子表 → 父表
        promptTreeRepository.deleteBySession(session);
        evaluationRepository.deleteBySession(session);
        weaknessRepository.deleteBySession(session);
        messageRepository.deleteBySession(session);
        sessionRepository.delete(session);
    }

    public List<InterviewSessionResponse> listSessions() {
        return sessionRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(s -> InterviewSessionResponse.builder()
                        .sessionId(s.getId())
                        .status(s.getStatus())
                        .totalQuestions(s.getTotalQuestions())
                        .createdAt(s.getCreatedAt())
                        .build())
                .toList();
    }

    public List<InterviewMessageDto> getHistory(Long sessionId) {
        sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("面试会话不存在"));
        return messageRepository.findBySessionIdOrderByRoundAsc(sessionId).stream()
                .map(m -> InterviewMessageDto.builder()
                        .id(m.getId())
                        .round(m.getRound())
                        .role(m.getRole())
                        .type(m.getType())
                        .content(m.getContent())
                        .createdAt(m.getCreatedAt())
                        .build())
                .toList();
    }

    // ── Private helpers ──

    private InterviewConfig loadConfig(Long configId) {
        if (configId != null) {
            return configRepository.findById(configId)
                    .orElseThrow(() -> new IllegalArgumentException("面试配置不存在"));
        }
        return null;
    }

    private Material loadMaterialContent(Long materialId) {
        if (materialId != null) {
            Material m = materialRepository.findById(materialId)
                    .orElseThrow(() -> new IllegalArgumentException("资料不存在 ID：" + materialId));
            materialService.loadContentFromDisk(m);
            return m;
        }
        return null;
    }

    private Material loadMaterialContentFromSession(Material m) {
        if (m != null) {
            materialService.loadContentFromDisk(m);
        }
        return m;
    }

    /**
     * Call LLM with system prompt + history, return raw content string.
     */
    private String callLlmWithHistory(String systemPrompt, List<InterviewMessage> history) {
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(ChatRequest.Message.builder().role("system").content(systemPrompt).build());

        for (InterviewMessage msg : history) {
            String role = "AI".equals(msg.getRole()) ? "assistant" : "user";
            messages.add(ChatRequest.Message.builder().role(role).content(msg.getContent()).build());
        }

        ChatRequest chatRequest = ChatRequest.builder()
                .messages(messages)
                .temperature(0.7)
                .maxTokens(2000)
                .build();

        return llmService.extractContent(llmService.chat(chatRequest));
    }

    /**
     * Call LLM with a simple system + user prompt (for first question).
     */
    private String callLlmForQuestion(String systemPrompt, String userPrompt) {
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(ChatRequest.Message.builder().role("system").content(systemPrompt).build());
        messages.add(ChatRequest.Message.builder().role("user").content(userPrompt).build());

        ChatRequest chatRequest = ChatRequest.builder()
                .messages(messages)
                .temperature(0.7)
                .maxTokens(500)
                .build();

        return llmService.extractContent(llmService.chat(chatRequest));
    }
}
