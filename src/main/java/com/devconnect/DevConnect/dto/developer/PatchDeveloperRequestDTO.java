package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record PatchDeveloperRequestDTO(
        @Pattern(regexp = "(?s).*\\S.*") @Size(min = 2, max = 100) String name,
        @Pattern(regexp = "(?s).*\\S.*") @Email @Size(max = 255) String email,
        @Pattern(regexp = "[+][1-9][0-9]{6,14}") String phoneNumber,
        @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String bio,
        @URL @Size(max = 255) String githubUrl,
        @URL @Size(max = 255) String linkedInUrl,
        @Min(0) @Max(60) Double yearsOfExperience,
        List<@NotNull Long> skillIds) {
}
