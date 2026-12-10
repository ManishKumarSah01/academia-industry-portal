package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.dto.response.SkillResponse;
import com.industryx.portal.entity.Skill;
import com.industryx.portal.repository.SkillRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/skills")
@RequiredArgsConstructor
@Tag(name = "Skills", description = "Skill catalog endpoints")
public class SkillController {

    private final SkillRepository skillRepo;

    @GetMapping
    @Operation(summary = "Get all active skills")
    public ResponseEntity<ApiResponse<List<SkillResponse>>> getAllSkills() {
        List<SkillResponse> skills = skillRepo.findByActiveTrue().stream()
            .map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(skills));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get skill by ID")
    public ResponseEntity<ApiResponse<SkillResponse>> getSkill(@PathVariable Long id) {
        Skill skill = skillRepo.findById(id)
            .orElseThrow(() -> new com.industryx.portal.exception.ResourceNotFoundException("Skill", id));
        return ResponseEntity.ok(ApiResponse.success(toResponse(skill)));
    }

    private SkillResponse toResponse(Skill s) {
        SkillResponse r = new SkillResponse();
        r.setId(s.getId());
        r.setName(s.getName());
        r.setCategory(s.getCategory());
        r.setDescription(s.getDescription());
        return r;
    }
}
