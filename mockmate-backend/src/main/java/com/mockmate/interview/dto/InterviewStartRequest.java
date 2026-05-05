package com.mockmate.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewStartRequest {
    private Long configId;
    private Long resumeMaterialId;
    private Long jdMaterialId;
}
