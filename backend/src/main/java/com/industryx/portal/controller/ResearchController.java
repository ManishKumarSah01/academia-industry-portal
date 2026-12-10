package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.entity.ResearchProject;
import com.industryx.portal.entity.User;
import com.industryx.portal.exception.ResourceNotFoundException;
import com.industryx.portal.repository.ResearchProjectRepository;
import com.industryx.portal.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/research")
@RequiredArgsConstructor
@Tag(name = "Research Collaboration", description = "Research and innovation project endpoints")
public class ResearchController {

    private final ResearchProjectRepository researchRepo;
    private final UserRepository userRepo;

    @GetMapping
    @Operation(summary = "Get all open research opportunities")
    public ResponseEntity<ApiResponse<Page<ResearchProject>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            researchRepo.findByStatus("OPEN", PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get research project details")
    public ResponseEntity<ApiResponse<ResearchProject>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
            researchRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Research project", id))));
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Post a new research opportunity")
    public ResponseEntity<ApiResponse<ResearchProject>> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ResearchProject project) {
        User user = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        project.setPostedBy(user);
        project.setStatus("OPEN");
        return ResponseEntity.ok(ApiResponse.success("Research project created",
            researchRepo.save(project)));
    }

    @PostMapping("/{id}/join")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Join a research collaboration")
    public ResponseEntity<ApiResponse<Void>> joinResearch(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ResearchProject project = researchRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Research project", id));
        project.getCollaborators().add(user);
        researchRepo.save(project);
        return ResponseEntity.ok(ApiResponse.success("Joined research collaboration", null));
    }
}
