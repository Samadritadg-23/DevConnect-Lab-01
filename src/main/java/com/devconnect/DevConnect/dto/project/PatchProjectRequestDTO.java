package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record PatchProjectRequestDTO(
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String projectTitle,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 255) String description,
        Long ownerId,
        @URL @Size(max = 255) String githubUrl,
        List<@NotNull Long> skillIds) {
}
