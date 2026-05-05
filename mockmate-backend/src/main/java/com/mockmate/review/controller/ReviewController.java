package com.mockmate.review.controller;

import com.mockmate.interview.dto.InterviewSessionResponse;
import com.mockmate.review.dto.PracticeRequest;
import com.mockmate.review.dto.ReviewResponse;
import com.mockmate.review.dto.ReviewResponse.ReviewWeakness;
import com.mockmate.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/{sessionId}")
    public ResponseEntity<ReviewResponse> getReview(@PathVariable Long sessionId) {
        return ResponseEntity.ok(reviewService.getReview(sessionId));
    }

    @GetMapping("/weaknesses")
    public ResponseEntity<List<ReviewWeakness>> getUnresolvedWeaknesses() {
        return ResponseEntity.ok(reviewService.getUnresolvedWeaknesses());
    }

    @PostMapping("/practice")
    public ResponseEntity<InterviewSessionResponse> createPracticeInterview(@RequestBody PracticeRequest request) {
        return ResponseEntity.ok(reviewService.createPracticeInterview(request));
    }
}
