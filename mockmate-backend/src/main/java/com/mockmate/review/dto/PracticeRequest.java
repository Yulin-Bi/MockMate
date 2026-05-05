package com.mockmate.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PracticeRequest {
    private List<Long> weaknessIds;  // which weaknesses to focus on
    private Long configId;           // optional: reuse a config template
}
