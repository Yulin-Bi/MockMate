package com.mockmate.knowledge.controller;

import com.mockmate.knowledge.dto.CrawlRequest;
import com.mockmate.knowledge.dto.ExtractRequest;
import com.mockmate.knowledge.dto.KnowledgeRequest;
import com.mockmate.knowledge.dto.KnowledgeResponse;
import com.mockmate.knowledge.service.KnowledgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    @PostMapping("/crawl")
    public ResponseEntity<KnowledgeResponse> crawl(@Valid @RequestBody CrawlRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeService.crawl(request));
    }

    @PostMapping("/extract")
    public ResponseEntity<KnowledgeResponse> extract(@RequestBody ExtractRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeService.extractWithAI(request));
    }

    @PostMapping("/upload")
    public ResponseEntity<List<KnowledgeResponse>> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeService.uploadFile(file));
    }

    @PostMapping
    public ResponseEntity<KnowledgeResponse> create(@Valid @RequestBody KnowledgeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(knowledgeService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<KnowledgeResponse>> list(
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String tag) {
        return ResponseEntity.ok(knowledgeService.list(company, tag));
    }

    @GetMapping("/companies")
    public ResponseEntity<List<KnowledgeResponse>> listCompanies() {
        return ResponseEntity.ok(knowledgeService.listCompanies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(knowledgeService.get(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<KnowledgeResponse> update(@PathVariable Long id, @Valid @RequestBody KnowledgeRequest request) {
        return ResponseEntity.ok(knowledgeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        knowledgeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
