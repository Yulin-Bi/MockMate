package com.mockmate.interview.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InterviewConfigRequest {

    @NotBlank(message = "配置名称不能为空")
    private String name;

    private String questionStyle;
    // e.g. "温和", "严肃", "犀利", or a custom description

    private String focusAreas;
    // JSON array: ["项目深挖", "八股原理", "场景题", "行为题"]
    // or custom free-text

    private String followUpLogic;
    // JSON describing follow-up rules, e.g.:
    // { "trigger_on_weak_answer": true, "max_depth": 3,
    //   "trigger_on_vague_answer": true, "follow_up_style": "deep_dive" }

    private Integer durationMinutes;
}
