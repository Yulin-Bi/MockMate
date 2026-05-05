package com.mockmate.interview.service;

import com.mockmate.interview.dto.InterviewConfigRequest;
import com.mockmate.interview.dto.InterviewConfigResponse;
import com.mockmate.interview.model.InterviewConfig;
import com.mockmate.interview.repository.InterviewConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InterviewConfigService {

    private final InterviewConfigRepository configRepository;

    @Transactional
    public InterviewConfigResponse createConfig(InterviewConfigRequest request) {
        InterviewConfig config = InterviewConfig.builder()
                .name(request.getName())
                .questionStyle(request.getQuestionStyle())
                .focusAreas(request.getFocusAreas())
                .followUpLogic(request.getFollowUpLogic())
                .durationMinutes(request.getDurationMinutes())
                .active(true)
                .build();
        config = configRepository.save(config);
        return mapToResponse(config);
    }

    public List<InterviewConfigResponse> listActiveConfigs() {
        return configRepository.findByActiveTrueOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse).toList();
    }

    public List<InterviewConfigResponse> listAllConfigs() {
        return configRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse).toList();
    }

    public InterviewConfigResponse getConfig(Long configId) {
        InterviewConfig config = configRepository.findById(configId)
                .orElseThrow(() -> new IllegalArgumentException("面试配置不存在"));
        return mapToResponse(config);
    }

    @Transactional
    public InterviewConfigResponse updateConfig(Long configId, InterviewConfigRequest request) {
        InterviewConfig config = configRepository.findById(configId)
                .orElseThrow(() -> new IllegalArgumentException("面试配置不存在"));
        config.setName(request.getName());
        config.setQuestionStyle(request.getQuestionStyle());
        config.setFocusAreas(request.getFocusAreas());
        config.setFollowUpLogic(request.getFollowUpLogic());
        config.setDurationMinutes(request.getDurationMinutes());
        config = configRepository.save(config);
        return mapToResponse(config);
    }

    @Transactional
    public void deleteConfig(Long configId) {
        InterviewConfig config = configRepository.findById(configId)
                .orElseThrow(() -> new IllegalArgumentException("面试配置不存在"));
        config.setActive(false);
        configRepository.save(config);
    }

    private InterviewConfigResponse mapToResponse(InterviewConfig c) {
        return InterviewConfigResponse.builder()
                .id(c.getId()).name(c.getName())
                .questionStyle(c.getQuestionStyle()).focusAreas(c.getFocusAreas())
                .followUpLogic(c.getFollowUpLogic()).durationMinutes(c.getDurationMinutes())
                .active(c.isActive()).createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
                .build();
    }
}
