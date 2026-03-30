package com.soundboard.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

public class Dtos {

    // ---- Auth DTOs ----

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50)
        private String username;
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 8, max = 100)
        private String password;
        @Size(max = 100)
        private String displayName;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuthResponse {
        private String token;
        private String username;
        private String role;
    }

    // ---- Sample DTOs ----

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class SampleCreateRequest {
        @NotBlank @Size(max = 200)
        private String name;
        @Size(max = 500)
        private String description;
        @DecimalMin("20.0") @DecimalMax("300.0")
        private Double bpm;
        @Size(max = 10)
        private String musicalKey;
        @Size(max = 50)
        private String genre;
        @Size(max = 50)
        private String instrument;
        private Boolean isLoop;
        private Set<String> tags;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class SampleUpdateRequest {
        @Size(max = 200)
        private String name;
        @Size(max = 500)
        private String description;
        @DecimalMin("20.0") @DecimalMax("300.0")
        private Double bpm;
        @Size(max = 10)
        private String musicalKey;
        @Size(max = 50)
        private String genre;
        @Size(max = 50)
        private String instrument;
        private Boolean isLoop;
        private Set<String> tags;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SampleResponse {
        private Long id;
        private String name;
        private String description;
        private Long fileSize;
        private Integer durationMs;
        private Integer sampleRate;
        private Double bpm;
        private String musicalKey;
        private String genre;
        private String instrument;
        private Boolean isLoop;
        private Set<String> tags;
        private String ownerUsername;
        private Integer downloadCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SampleSearchCriteria {
        private String query;
        private String genre;
        private String instrument;
        private String musicalKey;
        private Double bpmMin;
        private Double bpmMax;
        private Boolean isLoop;
        private String tag;
    }
}
