package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record CreateProjectRequestDTO(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank @Size(max = 255) String description,
        @NotNull Long ownerId,
        @URL @Size(max = 255) String githubUrl,
        List<@NotNull Long> skillIds) {
}
