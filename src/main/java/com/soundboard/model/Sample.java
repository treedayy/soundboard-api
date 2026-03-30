package com.soundboard.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "samples", indexes = {
    @Index(name = "idx_sample_genre", columnList = "genre"),
    @Index(name = "idx_sample_bpm", columnList = "bpm"),
    @Index(name = "idx_sample_key", columnList = "musical_key")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "sample_rate")
    private Integer sampleRate;

    // --- Music metadata ---

    @Column(precision = 2)
    private Double bpm;

    @Column(name = "musical_key", length = 10)
    private String musicalKey;

    @Column(length = 50)
    private String genre;

    @Column(length = 50)
    private String instrument;

    @Column(name = "is_loop")
    @Builder.Default
    private Boolean isLoop = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "sample_tags", joinColumns = @JoinColumn(name = "sample_id"))
    @Column(name = "tag", length = 50)
    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "download_count")
    @Builder.Default
    private Integer downloadCount = 0;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
