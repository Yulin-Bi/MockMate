package com.mockmate.interview.controller;

import com.mockmate.interview.dto.*;
import com.mockmate.interview.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/start")
    public ResponseEntity<InterviewSessionResponse> startInterview(@RequestBody InterviewStartRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewService.startInterview(request));
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<InterviewSessionResponse> submitAnswer(
            @PathVariable Long sessionId, @RequestBody InterviewAnswerRequest request) {
        return ResponseEntity.ok(interviewService.submitAnswer(sessionId, request));
    }

    @PostMapping("/{sessionId}/end")
    public ResponseEntity<Void> endInterview(@PathVariable Long sessionId) {
        interviewService.endInterview(sessionId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<InterviewSessionResponse>> listSessions() {
        return ResponseEntity.ok(interviewService.listSessions());
    }

    @GetMapping("/{sessionId}/history")
    public ResponseEntity<List<InterviewMessageDto>> getHistory(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getHistory(sessionId));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long sessionId) {
        interviewService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}
