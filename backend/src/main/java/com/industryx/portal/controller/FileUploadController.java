package com.industryx.portal.controller;

import com.industryx.portal.dto.response.ApiResponse;
import com.industryx.portal.repository.StudentProfileRepository;
import com.industryx.portal.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "File upload endpoints")
@SecurityRequirement(name = "bearerAuth")
@Slf4j
public class FileUploadController {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    private final StudentProfileRepository studentProfileRepo;
    private final UserRepository userRepo;

    @PostMapping("/resume")
    @Operation(summary = "Upload student resume (PDF, max 10MB)")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadResume(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        validateFile(file, "application/pdf");
        String filename = saveFile(file, "resumes");

        Long userId = userRepo.findByEmail(userDetails.getUsername())
            .orElseThrow().getId();
        studentProfileRepo.findByUserId(userId).ifPresent(profile -> {
            profile.setResumeUrl("/api/files/" + filename);
            studentProfileRepo.save(profile);
        });

        return ResponseEntity.ok(ApiResponse.success("Resume uploaded",
            Map.of("url", "/api/files/" + filename, "filename", filename)));
    }

    @PostMapping("/profile-picture")
    @Operation(summary = "Upload profile picture (image, max 5MB)")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadProfilePicture(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        validateFile(file, "image/");
        String filename = saveFile(file, "avatars");
        String url = "/api/files/" + filename;

        userRepo.findByEmail(userDetails.getUsername()).ifPresent(user -> {
            user.setProfilePicture(url);
            userRepo.save(user);
        });

        return ResponseEntity.ok(ApiResponse.success("Profile picture uploaded",
            Map.of("url", url, "filename", filename)));
    }

    private void validateFile(MultipartFile file, String requiredType) {
        if (file.isEmpty()) throw new com.industryx.portal.exception.BadRequestException("File is empty");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith(requiredType)) {
            throw new com.industryx.portal.exception.BadRequestException("Invalid file type");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new com.industryx.portal.exception.BadRequestException("File too large (max 10MB)");
        }
    }

    private String saveFile(MultipartFile file, String subDir) throws IOException {
        String ext = getExtension(file.getOriginalFilename());
        String filename = subDir + "/" + UUID.randomUUID() + "." + ext;
        Path uploadPath = Paths.get(uploadDir, filename);
        Files.createDirectories(uploadPath.getParent());
        file.transferTo(uploadPath.toFile());
        return filename;
    }

    private String getExtension(String filename) {
        if (filename == null) return "bin";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot + 1) : "bin";
    }
}
