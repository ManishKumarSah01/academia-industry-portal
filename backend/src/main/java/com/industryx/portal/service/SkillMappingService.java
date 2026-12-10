package com.industryx.portal.service;

import com.industryx.portal.dto.response.SkillMappingResponse;

import java.util.List;

public interface SkillMappingService {
    SkillMappingResponse computeMapping(Long studentId, Long jobId);
    List<SkillMappingResponse> computeAllMappingsForStudent(Long studentId);
    List<SkillMappingResponse> getBestMatchesForStudent(Long studentId, int limit);
}
