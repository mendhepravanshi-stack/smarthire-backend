
package com.smarthire.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.Map;
import java.util.UUID;
import com.smarthire.repository.CandidateProfileRepository;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final Path uploadDir =
            Paths.get("uploads").toAbsolutePath().normalize();

            private final CandidateProfileRepository profileRepository;

    public ResumeController(CandidateProfileRepository profileRepository) {
    this.profileRepository = profileRepository;

    System.out.println("RESUME UPLOAD LOCATION: " + uploadDir);
}

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            HttpSession session) throws IOException {

        String role = (String) session.getAttribute("role");

        if (session.getAttribute("userId") == null ||
                !"candidate".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Candidate access required!"));
        }

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please select a PDF file!"));
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Only PDF files are allowed!"));
        }

        Files.createDirectories(uploadDir);

        String fileName = UUID.randomUUID() + ".pdf";
        Path filePath = uploadDir.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);

        return ResponseEntity.ok(Map.of("fileName", fileName));
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable String fileName,
            HttpSession session) throws IOException {

        if (session.getAttribute("userId") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (!fileName.matches("[a-fA-F0-9-]+\\.pdf")) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = (Long) session.getAttribute("userId");
String role = (String) session.getAttribute("role");

if (!"candidate".equalsIgnoreCase(role)) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
}

boolean ownsResume = profileRepository
        .findByUserIdAndResumeFileName(userId, fileName)
        .isPresent();

if (!ownsResume) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
}

        Path filePath = uploadDir.resolve(fileName).normalize();

        if (!filePath.startsWith(uploadDir) ||
                !Files.exists(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}
