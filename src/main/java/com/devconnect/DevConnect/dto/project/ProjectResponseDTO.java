package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(
        Long id, String projectTitle, String description, Long ownerId,
        String githubUrl, List<String> techStack, LocalDateTime createdAt) {
}
