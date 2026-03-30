package com.soundboard.service;

import com.soundboard.dto.Dtos.*;
import com.soundboard.model.Sample;
import com.soundboard.model.User;
import com.soundboard.repository.SampleRepository;
import com.soundboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SampleService {

    private final SampleRepository sampleRepository;
    private final UserRepository userRepository;

    @Value("${upload.dir}")
    private String uploadDir;

    public SampleResponse create(SampleCreateRequest request, MultipartFile file, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String filePath = saveFile(file);

        Sample sample = Sample.builder()
                .name(request.getName())
                .description(request.getDescription())
                .filePath(filePath)
                .fileSize(file.getSize())
                .bpm(request.getBpm())
                .musicalKey(request.getMusicalKey())
                .genre(request.getGenre())
                .instrument(request.getInstrument())
                .isLoop(request.getIsLoop() != null ? request.getIsLoop() : false)
                .tags(request.getTags() != null ? request.getTags() : new java.util.HashSet<>())
                .owner(owner)
                .build();

        return toResponse(sampleRepository.save(sample));
    }

    public SampleResponse getById(Long id) {
        return toResponse(findSampleOrThrow(id));
    }

    public Page<SampleResponse> getAll(Pageable pageable) {
        return sampleRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<SampleResponse> getByOwner(String username, Pageable pageable) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return sampleRepository.findByOwnerId(owner.getId(), pageable).map(this::toResponse);
    }

    public Page<SampleResponse> search(SampleSearchCriteria criteria, Pageable pageable) {
        return sampleRepository.advancedSearch(
                criteria.getQuery(),
                criteria.getGenre(),
                criteria.getInstrument(),
                criteria.getMusicalKey(),
                criteria.getBpmMin(),
                criteria.getBpmMax(),
                criteria.getIsLoop(),
                pageable
        ).map(this::toResponse);
    }

    public Page<SampleResponse> searchByText(String query, Pageable pageable) {
        return sampleRepository.searchByText(query, pageable).map(this::toResponse);
    }

    public Page<SampleResponse> findByTag(String tag, Pageable pageable) {
        return sampleRepository.findByTag(tag, pageable).map(this::toResponse);
    }

    public SampleResponse update(Long id, SampleUpdateRequest request, String username) {
        Sample sample = findSampleOrThrow(id);
        verifyOwnership(sample, username);

        if (request.getName() != null) sample.setName(request.getName());
        if (request.getDescription() != null) sample.setDescription(request.getDescription());
        if (request.getBpm() != null) sample.setBpm(request.getBpm());
        if (request.getMusicalKey() != null) sample.setMusicalKey(request.getMusicalKey());
        if (request.getGenre() != null) sample.setGenre(request.getGenre());
        if (request.getInstrument() != null) sample.setInstrument(request.getInstrument());
        if (request.getIsLoop() != null) sample.setIsLoop(request.getIsLoop());
        if (request.getTags() != null) sample.setTags(request.getTags());

        return toResponse(sampleRepository.save(sample));
    }

    public void delete(Long id, String username) {
        Sample sample = findSampleOrThrow(id);
        verifyOwnership(sample, username);

        try {
            Files.deleteIfExists(Paths.get(sample.getFilePath()));
        } catch (IOException ignored) {}

        sampleRepository.delete(sample);
    }

    public byte[] downloadFile(Long id) {
        Sample sample = findSampleOrThrow(id);
        sample.setDownloadCount(sample.getDownloadCount() + 1);
        sampleRepository.save(sample);

        try {
            return Files.readAllBytes(Paths.get(sample.getFilePath()));
        } catch (IOException e) {
            throw new RuntimeException("File not found on disk");
        }
    }

    // ---- Helpers ----

    private Sample findSampleOrThrow(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Sample not found with id: " + id));
    }

    private void verifyOwnership(Sample sample, String username) {
        if (!sample.getOwner().getUsername().equals(username)) {
            throw new SecurityException("You don't own this sample");
        }
    }

    private String saveFile(MultipartFile file) {
        try {
            Path dir = Paths.get(uploadDir);
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path target = dir.resolve(filename);
            Files.copy(file.getInputStream(), target);
            return target.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }
    }

    private SampleResponse toResponse(Sample s) {
        return SampleResponse.builder()
                .id(s.getId())
                .name(s.getName())
                .description(s.getDescription())
                .fileSize(s.getFileSize())
                .durationMs(s.getDurationMs())
                .sampleRate(s.getSampleRate())
                .bpm(s.getBpm())
                .musicalKey(s.getMusicalKey())
                .genre(s.getGenre())
                .instrument(s.getInstrument())
                .isLoop(s.getIsLoop())
                .tags(s.getTags())
                .ownerUsername(s.getOwner().getUsername())
                .downloadCount(s.getDownloadCount())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
