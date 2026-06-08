package com.mockmate.knowledge.engine;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Simple web scraper that attempts to extract interview-related content
 * from common Chinese interview experience sites (牛客网, etc).
 */
@Component
@Slf4j
public class InterviewCrawler {

    /**
     * Crawl interview style + questions for a company.
     * Tries multiple sources and merges results.
     */
    public CrawlResult crawl(String companyName, String sourceUrl, String position) {
        CrawlResult result = new CrawlResult();
        result.setCompanyName(companyName);
        result.setPosition(position);

        try {
            if (sourceUrl != null && !sourceUrl.isBlank()) {
                crawlFromUrl(sourceUrl, result);
            } else {
                // Try to search and crawl from known sources
                String searchUrl = "https://www.nowcoder.com/search?type=post&query=" +
                        java.net.URLEncoder.encode(companyName + " 面试 面经", "UTF-8");
                crawlFromUrl(searchUrl, result);
            }
        } catch (Exception e) {
            log.warn("Crawl failed for {}: {}", companyName, e.getMessage());
            result.setStyle("爬取失败，请手动录入或重试");
        }

        if (result.getStyle() == null || result.getStyle().isBlank()) {
            result.setStyle("请手动录入 " + companyName + " 的面试风格");
        }

        return result;
    }

    private void crawlFromUrl(String url, CrawlResult result) {
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(15000)
                    .get();

            // Extract text content
            String text = doc.body().text();

            // Try to extract interview style patterns
            extractStyleFromText(text, result);

            // Try to extract questions
            extractQuestionsFromText(text, result);

            result.setSourceUrl(url);

        } catch (Exception e) {
            log.warn("Failed to crawl {}: {}", url, e.getMessage());
        }
    }

    private void extractStyleFromText(String text, CrawlResult result) {
        // Look for common interview style keywords
        List<String> styleHints = new ArrayList<>();

        if (text.contains("算法") || text.contains("手撕") || text.contains("算法题"))
            styleHints.add("重视算法题");
        if (text.contains("八股") || text.contains("基础"))
            styleHints.add("八股基础考察较深");
        if (text.contains("项目") || text.contains("深挖") || text.contains("项目经历"))
            styleHints.add("深挖项目经历");
        if (text.contains("系统设计") || text.contains("架构"))
            styleHints.add("涉及系统设计");
        if (text.contains("场景题") || text.contains("场景"))
            styleHints.add("场景题较多");
        if (text.contains("压力面") || text.contains("追问"))
            styleHints.add("追问较深，偏向压力面");
        if (text.contains("HR面") || text.contains("行为面试"))
            styleHints.add("包含行为面试");

        if (!styleHints.isEmpty()) {
            result.setStyle(styleHints.stream().distinct().collect(Collectors.joining("；")));
        }
    }

    private void extractQuestionsFromText(String text, CrawlResult result) {
        // Simple heuristic: look for question-like patterns ending with ?
        List<String> questions = new ArrayList<>();
        String[] sentences = text.split("[。！？\\n]");
        for (String s : sentences) {
            s = s.trim();
            if (s.length() > 10 && s.length() < 200 &&
                (s.contains("？") || s.contains("?") ||
                 s.contains("问") || s.contains("考") || s.contains("面到"))) {
                questions.add(s);
            }
        }
        result.setQuestions(questions.stream().distinct().limit(20).toList());
    }

    @lombok.Data
    public static class CrawlResult {
        private String companyName;
        private String style;
        private List<String> questions = new ArrayList<>();
        private String sourceUrl;
        private String position;
    }
}
