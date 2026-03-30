package com.soundboard.controller;

import com.soundboard.dto.Dtos.*;
import com.soundboard.service.SampleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/samples")
@RequiredArgsConstructor
public class SampleController {

    private final SampleService sampleService;

    // ---- Create ----

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SampleResponse> create(
            @Valid @RequestPart("metadata") SampleCreateRequest metadata,
            @RequestPart("file") MultipartFile file,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sampleService.create(metadata, file, auth.getName()));
    }

    // ---- Read ----

    @GetMapping("/{id}")
    public ResponseEntity<SampleResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sampleService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<SampleResponse>> getAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(sampleService.getAll(pageable));
    }

    @GetMapping("/mine")
    public ResponseEntity<Page<SampleResponse>> getMySamples(
            Authentication auth,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(sampleService.getByOwner(auth.getName(), pageable));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<Page<SampleResponse>> getByUser(
            @PathVariable String username,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(sampleService.getByOwner(username, pageable));
    }

    // ---- Search ----

    @GetMapping("/search")
    public ResponseEntity<Page<SampleResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String instrument,
            @RequestParam(required = false) String musicalKey,
            @RequestParam(required = false) Double bpmMin,
            @RequestParam(required = false) Double bpmMax,
            @RequestParam(required = false) Boolean isLoop,
            @PageableDefault(size = 20) Pageable pageable) {

        SampleSearchCriteria criteria = SampleSearchCriteria.builder()
                .query(query)
                .genre(genre)
                .instrument(instrument)
                .musicalKey(musicalKey)
                .bpmMin(bpmMin)
                .bpmMax(bpmMax)
                .isLoop(isLoop)
                .build();

        return ResponseEntity.ok(sampleService.search(criteria, pageable));
    }

    @GetMapping("/tag/{tag}")
    public ResponseEntity<Page<SampleResponse>> findByTag(
            @PathVariable String tag,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(sampleService.findByTag(tag, pageable));
    }

    // ---- Update ----

    @PutMapping("/{id}")
    public ResponseEntity<SampleResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SampleUpdateRequest request,
            Authentication auth) {
        return ResponseEntity.ok(sampleService.update(id, request, auth.getName()));
    }

    // ---- Delete ----

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        sampleService.delete(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    // ---- Download ----

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        byte[] data = sampleService.downloadFile(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sample_" + id + "\"")
                .body(data);
    }
}
