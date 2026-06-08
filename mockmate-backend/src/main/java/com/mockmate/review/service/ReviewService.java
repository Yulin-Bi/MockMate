package com.mockmate.review.service;

import com.mockmate.interview.dto.InterviewSessionResponse;
import com.mockmate.interview.model.*;
import com.mockmate.interview.repository.*;
import com.mockmate.llm.LlmService;
import com.mockmate.llm.dto.ChatRequest;
import com.mockmate.review.dto.PracticeRequest;
import com.mockmate.review.dto.ReviewResponse;
import com.mockmate.review.dto.ReviewResponse.PromptTreeNode;
import com.mockmate.review.dto.ReviewResponse.ReviewConversation;
import com.mockmate.review.dto.ReviewResponse.ReviewWeakness;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewService {

    private final InterviewSessionRepository sessionRepository;
    private final InterviewMessageRepository messageRepository;
    private final InterviewEvaluationRepository evaluationRepository;
    private final InterviewWeaknessRepository weaknessRepository;
    private final InterviewPromptTreeRepository promptTreeRepository;
    private final LlmService llmService;

    public ReviewResponse getReview(Long sessionId) {
        InterviewSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("面试会话不存在"));

        List<ReviewConversation> conversations = buildConversations(sessionId);
        List<ReviewWeakness> weaknesses = weaknessRepository.findBySessionId(sessionId).stream()
                .map(w -> ReviewWeakness.builder()
                        .id(w.getId()).tag(w.getTag()).description(w.getDescription())
                        .roundDetected(w.getRoundDetected()).confidence(w.getConfidence())
                        .addressed(w.isAddressed()).build())
                .toList();
        List<List<PromptTreeNode>> promptTrees = buildPromptTrees(sessionId);

        return ReviewResponse.builder()
                .sessionId(sessionId).status(session.getStatus())
                .totalQuestions(session.getTotalQuestions())
                .conversations(conversations).weaknesses(weaknesses)
                .promptTrees(promptTrees)
                .startedAt(session.getStartedAt()).endedAt(session.getEndedAt())
                .createdAt(session.getCreatedAt()).build();
    }

    public List<ReviewWeakness> getUnresolvedWeaknesses() {
        return weaknessRepository.findByAddressedFalseOrderByCreatedAtDesc().stream()
                .map(w -> ReviewWeakness.builder()
                        .id(w.getId()).tag(w.getTag()).description(w.getDescription())
                        .roundDetected(w.getRoundDetected()).confidence(w.getConfidence())
                        .addressed(w.isAddressed()).build())
                .toList();
    }

    @Transactional
    public InterviewSessionResponse createPracticeInterview(PracticeRequest request) {
        List<InterviewWeakness> weaknesses = weaknessRepository.findAllById(request.getWeaknessIds());
        if (weaknesses.isEmpty()) throw new IllegalArgumentException("请选择至少一个薄弱点");

        String weaknessTags = weaknesses.stream()
                .map(w -> w.getTag() + (w.getDescription() != null ? " (" + w.getDescription() + ")" : ""))
                .distinct().limit(10)
                .collect(Collectors.joining(", "));

        // Create session
        InterviewSession session = InterviewSession.builder()
                .status("IN_PROGRESS")
                .startedAt(LocalDateTime.now())
                .totalQuestions(0)
                .build();
        session = sessionRepository.save(session);

        // Mark weaknesses as addressed
        for (InterviewWeakness w : weaknesses) {
            w.setPracticeCount(w.getPracticeCount() + 1);
            w.setAddressed(true);
        }
        weaknessRepository.saveAll(weaknesses);

        // Generate the first practice question
        String systemPrompt = buildPracticeFirstQuestionPrompt(weaknessTags);
        String firstQuestion = callLlmForQuestion(systemPrompt);

        InterviewMessage aiMsg = InterviewMessage.builder()
                .session(session)
                .round(1)
                .role("AI")
                .type("QUESTION")
                .content(firstQuestion)
                .build();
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

    private String buildPracticeFirstQuestionPrompt(String weaknessTags) {
        return """
            # 角色设定
            你是一名资深面试官。求职者正在进行薄弱点针对性加练。

            ## 薄弱知识点
            %s

            ## 任务
            根据上述薄弱知识点，给出面试的第一个问题，帮求职者查漏补缺。
            直接输出问题本身，不要加任何前缀或解释。
            """.formatted(weaknessTags);
    }

    private String callLlmForQuestion(String systemPrompt) {
        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(ChatRequest.Message.builder().role("system").content(systemPrompt).build());
        messages.add(ChatRequest.Message.builder().role("user").content("请开始提问").build());

        ChatRequest chatRequest = ChatRequest.builder()
                .messages(messages)
                .temperature(0.7)
                .maxTokens(500)
                .build();

        return llmService.extractContent(llmService.chat(chatRequest));
    }

    private List<ReviewConversation> buildConversations(Long sessionId) {
        List<InterviewMessage> messages = messageRepository.findBySessionIdOrderByRoundAsc(sessionId);
        List<InterviewEvaluation> evaluations = evaluationRepository.findBySessionIdOrderByRoundAsc(sessionId);
        Map<Integer, InterviewEvaluation> evalMap = evaluations.stream()
                .collect(Collectors.toMap(InterviewEvaluation::getRound, e -> e, (a, b) -> a));

        List<ReviewConversation> conversations = new ArrayList<>();
        String currentQuestion = null, currentAnswer = null;
        int currentRound = 0;

        for (InterviewMessage msg : messages) {
            if ("QUESTION".equals(msg.getType()) && "AI".equals(msg.getRole())) {
                if (currentQuestion != null && currentAnswer != null) {
                    InterviewEvaluation eval = evalMap.get(currentRound);
                    conversations.add(ReviewConversation.builder()
                            .round(currentRound).question(currentQuestion)
                            .userAnswer(currentAnswer)
                            .evaluation(eval != null ? eval.getEvaluation() : null)
                            .correctAnswer(eval != null ? eval.getCorrectAnswer() : null)
                            .build());
                }
                currentQuestion = msg.getContent();
                currentRound = msg.getRound();
                currentAnswer = null;
            } else if ("ANSWER".equals(msg.getType()) && "USER".equals(msg.getRole())) {
                currentAnswer = msg.getContent();
            }
        }
        if (currentQuestion != null) {
            InterviewEvaluation eval = evalMap.get(currentRound);
            conversations.add(ReviewConversation.builder()
                    .round(currentRound).question(currentQuestion)
                    .userAnswer(currentAnswer)
                    .evaluation(eval != null ? eval.getEvaluation() : null)
                    .correctAnswer(eval != null ? eval.getCorrectAnswer() : null)
                    .build());
        }
        return conversations;
    }

    private List<List<PromptTreeNode>> buildPromptTrees(Long sessionId) {
        List<InterviewPromptTree> allNodes = promptTreeRepository
                .findBySessionIdOrderByRoundAscDepthAsc(sessionId);
        Map<Integer, List<PromptTreeNode>> grouped = allNodes.stream()
                .collect(Collectors.groupingBy(InterviewPromptTree::getRound,
                        Collectors.mapping(n -> PromptTreeNode.builder()
                                .id(n.getId()).question(n.getQuestion())
                                .questionType(n.getQuestionType())
                                .depth(n.getDepth()).orderIndex(n.getOrderIndex()).build(),
                                Collectors.toList())));
        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue).toList();
    }
}
