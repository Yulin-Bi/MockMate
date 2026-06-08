package com.mockmate.knowledge.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmate.knowledge.dto.CrawlRequest;
import com.mockmate.knowledge.dto.ExtractRequest;
import com.mockmate.knowledge.dto.KnowledgeRequest;
import com.mockmate.knowledge.dto.KnowledgeResponse;
import com.mockmate.knowledge.engine.InterviewCrawler;
import com.mockmate.knowledge.engine.InterviewCrawler.CrawlResult;
import com.mockmate.knowledge.model.InterviewKnowledgeBase;
import com.mockmate.knowledge.repository.KnowledgeRepository;
import com.mockmate.llm.LlmService;
import com.mockmate.llm.dto.ChatRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeService {

    private final KnowledgeRepository knowledgeRepository;
    private final InterviewCrawler crawler;
    private final LlmService llmService;
    private final ObjectMapper objectMapper;

    public List<KnowledgeResponse> list(String company, String tag) {
        List<InterviewKnowledgeBase> list;
        if (company != null && !company.isBlank()) {
            list = knowledgeRepository.findByCompanyNameContainingIgnoreCaseOrderByCreatedAtDesc(company);
        } else if (tag != null && !tag.isBlank()) {
            list = knowledgeRepository.findByTagsContainingIgnoreCaseOrderByCreatedAtDesc(tag);
        } else {
            list = knowledgeRepository.findAllByOrderByCreatedAtDesc();
        }
        return list.stream().map(this::toResponse).toList();
    }

    public KnowledgeResponse get(Long id) {
        return toResponse(knowledgeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("题库记录不存在")));
    }

    @Transactional
    public KnowledgeResponse create(KnowledgeRequest request) {
        InterviewKnowledgeBase kb = InterviewKnowledgeBase.builder()
                .companyName(request.getCompanyName())
                .interviewStyle(request.getInterviewStyle())
                .commonQuestions(request.getCommonQuestions())
                .source(request.getSource() != null ? request.getSource() : "MANUAL")
                .tags(request.getTags())
                .sourceUrl(request.getSourceUrl())
                .position(request.getPosition())
                .build();
        return toResponse(knowledgeRepository.save(kb));
    }

    @Transactional
    public KnowledgeResponse update(Long id, KnowledgeRequest request) {
        InterviewKnowledgeBase kb = knowledgeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("题库记录不存在"));
        kb.setCompanyName(request.getCompanyName());
        kb.setInterviewStyle(request.getInterviewStyle());
        kb.setCommonQuestions(request.getCommonQuestions());
        kb.setTags(request.getTags());
        kb.setSourceUrl(request.getSourceUrl());
        kb.setPosition(request.getPosition());
        return toResponse(knowledgeRepository.save(kb));
    }

    @Transactional
    public void delete(Long id) {
        knowledgeRepository.deleteById(id);
    }

    @Transactional
    public KnowledgeResponse crawl(CrawlRequest request) {
        CrawlResult result = crawler.crawl(
                request.getCompanyName(), request.getSourceUrl(), request.getPosition());

        // Build questions JSON
        String questionsJson = "[]";
        try {
            List<Map<String, String>> qList = result.getQuestions().stream()
                    .map(q -> {
                        Map<String, String> m = new LinkedHashMap<>();
                        m.put("question", q);
                        m.put("category", "");
                        m.put("difficulty", "");
                        return m;
                    }).toList();
            questionsJson = objectMapper.writeValueAsString(qList);
        } catch (JsonProcessingException ignored) {}

        InterviewKnowledgeBase kb = InterviewKnowledgeBase.builder()
                .companyName(result.getCompanyName())
                .interviewStyle(result.getStyle())
                .commonQuestions(questionsJson)
                .source("CRAWLED")
                .sourceUrl(result.getSourceUrl())
                .position(result.getPosition())
                .build();

        return toResponse(knowledgeRepository.save(kb));
    }

    @Transactional
    public List<KnowledgeResponse> uploadFile(MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String trimmed = content.trim();

            List<Map<String, Object>> items;
            if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
                items = parseJson(trimmed);
            } else if (trimmed.startsWith("# ")) {
                items = parseMarkdown(trimmed);
            } else {
                throw new RuntimeException("无法识别格式：请使用 Markdown（以 # 开头）或 JSON（以 [ 或 { 开头）\n" +
                        "模板下载：查看页面上的「格式说明」");
            }

            List<InterviewKnowledgeBase> saved = new ArrayList<>();
            for (Map<String, Object> item : items) {
                String qStr = item.containsKey("commonQuestions") ?
                        objectMapper.writeValueAsString(item.get("commonQuestions")) : "[]";
                InterviewKnowledgeBase kb = InterviewKnowledgeBase.builder()
                        .companyName(String.valueOf(item.getOrDefault("companyName", "未知")))
                        .interviewStyle(String.valueOf(item.getOrDefault("interviewStyle", "")))
                        .commonQuestions(qStr)
                        .tags(String.valueOf(item.getOrDefault("tags", "")))
                        .source("USER_UPLOAD")
                        .position(String.valueOf(item.getOrDefault("position", "")))
                        .build();
                saved.add(knowledgeRepository.save(kb));
            }
            return saved.stream().map(this::toResponse).toList();
        } catch (RuntimeException e) { throw e; }
        catch (Exception e) {
            throw new RuntimeException("文件解析失败: " + e.getMessage());
        }
    }

    // ── JSON parser ──
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseJson(String content) throws JsonProcessingException {
        if (content.startsWith("[")) {
            return objectMapper.readValue(content, List.class);
        }
        return List.of(objectMapper.readValue(content, Map.class));
    }

    // ── Markdown parser ──
    private List<Map<String, Object>> parseMarkdown(String content) {
        List<Map<String, Object>> companies = new ArrayList<>();

        // Split by top-level "# " headings (each is one company)
        String[] blocks = content.split("\\n(?=# )");
        for (String block : blocks) {
            block = block.trim();
            if (block.isEmpty()) continue;

            Map<String, Object> item = new LinkedHashMap<>();
            String[] lines = block.split("\\n");
            List<Map<String, String>> questions = new ArrayList<>();
            StringBuilder questionText = new StringBuilder();
            Map<String, String> currentQ = null;

            for (int i = 0; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("# ") && i == 0) {
                    // Company name: "# 字节跳动" or "# 公司: 字节跳动"
                    String name = line.substring(2).trim();
                    if (name.startsWith("公司:") || name.startsWith("公司："))
                        name = name.substring(name.indexOf(":") + 1).replace("：", "").trim();
                    item.put("companyName", name);
                } else if (line.startsWith("## ")) {
                    // Section header: skip but save pending question
                    if (currentQ != null && !questionText.isEmpty()) {
                        currentQ.put("question", questionText.toString().trim());
                        questions.add(currentQ);
                    }
                    currentQ = null;
                    questionText = new StringBuilder();
                } else if (line.startsWith("- **岗位") || line.startsWith("- **职位")) {
                    item.put("position", extractValue(line));
                } else if (line.startsWith("- **标签")) {
                    item.put("tags", extractValue(line));
                } else if (line.startsWith("- **风格") || line.startsWith("- **面试风格")) {
                    item.put("interviewStyle", extractValue(line));
                } else if (line.contains("**:") || line.contains("**：")) {
                    // Key-value line
                    String key = line.substring(line.indexOf("**") + 2, line.indexOf("**", line.indexOf("**") + 1));
                    String val = extractValue(line);
                    if (key.contains("岗位") || key.contains("职位")) item.put("position", val);
                    else if (key.contains("标签")) item.put("tags", val);
                    else if (key.contains("风格")) item.put("interviewStyle", val);
                } else if (line.matches("^\\d+\\..*") || line.startsWith("- ") || line.startsWith("* ")) {
                    // New question: "1. xxx" or "- xxx"
                    if (currentQ != null && !questionText.isEmpty()) {
                        currentQ.put("question", questionText.toString().trim());
                        questions.add(currentQ);
                    }
                    currentQ = new LinkedHashMap<>();
                    currentQ.put("category", "");
                    currentQ.put("difficulty", "");
                    String q = line.replaceFirst("^\\d+\\.\\s*", "").replaceFirst("^[-*]\\s*", "");
                    questionText = new StringBuilder(q);
                } else if (line.startsWith("- 类别:") || line.startsWith("- 类别：") ||
                           line.startsWith("- 分类:") || line.startsWith("- 分类：") ||
                           line.startsWith("- category:") || line.startsWith("- category：")) {
                    if (currentQ != null) currentQ.put("category", extractValue(line));
                } else if (line.startsWith("- 难度:") || line.startsWith("- 难度：") ||
                           line.startsWith("- difficulty:") || line.startsWith("- difficulty：")) {
                    if (currentQ != null) currentQ.put("difficulty", extractValue(line));
                } else if (line.startsWith("- ") || line.startsWith("* ")) {
                    // Could be a sub-bullet or standalone question
                } else {
                    // Continuation of question or style text
                    if (currentQ != null) {
                        questionText.append(" ").append(line);
                    } else if (item.containsKey("interviewStyle") && item.get("interviewStyle").toString().isEmpty()) {
                        // Style section text
                        item.put("interviewStyle", line);
                    } else {
                        // Fallback: treat as a question
                        currentQ = new LinkedHashMap<>();
                        currentQ.put("category", "");
                        currentQ.put("difficulty", "");
                        questionText = new StringBuilder(line);
                    }
                }
            }

            // Save last question
            if (currentQ != null && !questionText.isEmpty()) {
                currentQ.put("question", questionText.toString().trim());
                questions.add(currentQ);
            }

            item.put("commonQuestions", questions);
            companies.add(item);
        }
        return companies;
    }

    private String extractValue(String line) {
        int colonIdx = line.indexOf(":");
        if (colonIdx < 0) colonIdx = line.indexOf("：");
        if (colonIdx < 0) return line.replaceAll("^[-*#]+\\s*\\*\\*", "").replaceAll("\\*\\*$", "").trim();
        return line.substring(colonIdx + 1).replace("：", "").trim();
    }

    @Transactional
    public KnowledgeResponse extractWithAI(ExtractRequest request) {
        String text = request.getContent();

        // If URL provided, fetch content first
        if ((text == null || text.isBlank()) && request.getSourceUrl() != null) {
            try {
                text = Jsoup.connect(request.getSourceUrl())
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                        .timeout(15000)
                        .get().body().text();
            } catch (Exception e) {
                throw new RuntimeException("无法访问该链接: " + e.getMessage());
            }
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("请粘贴面经文本或提供链接");
        }

        // Truncate if too long (save tokens)
        if (text.length() > 8000) text = text.substring(0, 8000);

        String prompt = """
            你是面试题库解析器。从以下面经/面试经验文本中，提取结构化信息。

            要求：
            1. 只提取面试相关的内容（公司名、风格、题目）
            2. 题目要原文保留，不要改写
            3. 推断 category 和 difficulty（可选）

            严格输出 JSON，不要任何其他内容：
            {
              "companyName": "企业名",
              "position": "岗位方向（可为空字符串）",
              "tags": "逗号分隔的标签",
              "interviewStyle": "一句话概括面试风格",
              "commonQuestions": [
                {"question": "原题", "category": "分类", "difficulty": "简单/中等/困难"}
              ]
            }

            面经原文：
            ---
            %s
            ---
            """.formatted(text);

        List<ChatRequest.Message> messages = new ArrayList<>();
        messages.add(ChatRequest.Message.builder().role("user").content(prompt).build());

        ChatRequest chatRequest = ChatRequest.builder()
                .messages(messages).temperature(0.2).maxTokens(2000).build();

        String json = llmService.extractContent(llmService.chat(chatRequest));
        json = json.trim();
        // Strip markdown code fences if present
        if (json.startsWith("```")) {
            json = json.replaceAll("```json\\s*|```\\s*", "").trim();
        }

        Map<String, Object> result;
        try {
            result = objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("AI 返回格式异常，请重试。原始返回: " + json.substring(0, Math.min(200, json.length())));
        }

        String questionsJson = "[]";
        try {
            Object q = result.get("commonQuestions");
            questionsJson = objectMapper.writeValueAsString(q != null ? q : List.of());
        } catch (JsonProcessingException ignored) {}

        InterviewKnowledgeBase kb = InterviewKnowledgeBase.builder()
                .companyName(String.valueOf(result.getOrDefault("companyName", "未知")))
                .interviewStyle(String.valueOf(result.getOrDefault("interviewStyle", "")))
                .commonQuestions(questionsJson)
                .tags(String.valueOf(result.getOrDefault("tags", "")))
                .source("AI_EXTRACTED")
                .sourceUrl(request.getSourceUrl())
                .position(String.valueOf(result.getOrDefault("position", "")))
                .build();

        return toResponse(knowledgeRepository.save(kb));
    }

    public List<KnowledgeResponse> listCompanies() {
        return knowledgeRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(k -> KnowledgeResponse.builder()
                        .id(k.getId())
                        .companyName(k.getCompanyName())
                        .interviewStyle(k.getInterviewStyle())
                        .tags(k.getTags())
                        .position(k.getPosition())
                        .build())
                .toList();
    }

    private KnowledgeResponse toResponse(InterviewKnowledgeBase kb) {
        return KnowledgeResponse.builder()
                .id(kb.getId())
                .companyName(kb.getCompanyName())
                .interviewStyle(kb.getInterviewStyle())
                .commonQuestions(kb.getCommonQuestions())
                .source(kb.getSource())
                .tags(kb.getTags())
                .sourceUrl(kb.getSourceUrl())
                .position(kb.getPosition())
                .createdAt(kb.getCreatedAt())
                .build();
    }
}
