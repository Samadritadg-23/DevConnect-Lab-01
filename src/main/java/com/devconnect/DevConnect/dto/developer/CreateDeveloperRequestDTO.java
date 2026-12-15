package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record CreateDeveloperRequestDTO(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Pattern(regexp = "[+][1-9][0-9]{6,14}") String phoneNumber,
        @NotBlank @Size(max = 2000) String bio,
        @URL @Size(max = 255) String githubUrl,
        @URL @Size(max = 255) String linkedInUrl,
        @NotNull @Min(0) @Max(60) Double yearsOfExperience,
        List<@NotNull Long> skillIds) {
}
