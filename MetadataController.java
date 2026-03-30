package com.soundboard.controller;

import com.soundboard.repository.SampleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/metadata")
@RequiredArgsConstructor
public class MetadataController {

    private final SampleRepository sampleRepository;

    @GetMapping("/genres")
    public ResponseEntity<List<String>> getGenres() {
        return ResponseEntity.ok(sampleRepository.findAllGenres());
    }

    @GetMapping("/instruments")
    public ResponseEntity<List<String>> getInstruments() {
        return ResponseEntity.ok(sampleRepository.findAllInstruments());
    }

    @GetMapping("/keys")
    public ResponseEntity<List<String>> getMusicalKeys() {
        return ResponseEntity.ok(List.of(
                "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B",
                "Cm", "C#m", "Dm", "D#m", "Em", "Fm", "F#m", "Gm", "G#m", "Am", "A#m", "Bm"
        ));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("totalSamples", sampleRepository.count());
        stats.put("genres", (long) sampleRepository.findAllGenres().size());
        stats.put("instruments", (long) sampleRepository.findAllInstruments().size());
        return ResponseEntity.ok(stats);
    }
}
