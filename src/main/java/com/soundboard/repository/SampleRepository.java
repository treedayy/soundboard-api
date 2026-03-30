package com.soundboard.repository;

import com.soundboard.model.Sample;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SampleRepository extends JpaRepository<Sample, Long> {

    Page<Sample> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Sample> findByGenreIgnoreCase(String genre, Pageable pageable);

    Page<Sample> findByInstrumentIgnoreCase(String instrument, Pageable pageable);

    Page<Sample> findByMusicalKeyIgnoreCase(String musicalKey, Pageable pageable);

    Page<Sample> findByBpmBetween(Double min, Double max, Pageable pageable);

    Page<Sample> findByIsLoop(Boolean isLoop, Pageable pageable);

    @Query("SELECT s FROM Sample s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "OR LOWER(s.description) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Sample> searchByText(@Param("q") String query, Pageable pageable);

    @Query("SELECT s FROM Sample s JOIN s.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<Sample> findByTag(@Param("tag") String tag, Pageable pageable);

    @Query("SELECT s FROM Sample s WHERE " +
           "(:query IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:genre IS NULL OR LOWER(s.genre) = LOWER(:genre)) AND " +
           "(:instrument IS NULL OR LOWER(s.instrument) = LOWER(:instrument)) AND " +
           "(:musicalKey IS NULL OR LOWER(s.musicalKey) = LOWER(:musicalKey)) AND " +
           "(:bpmMin IS NULL OR s.bpm >= :bpmMin) AND " +
           "(:bpmMax IS NULL OR s.bpm <= :bpmMax) AND " +
           "(:isLoop IS NULL OR s.isLoop = :isLoop)")
    Page<Sample> advancedSearch(
            @Param("query") String query,
            @Param("genre") String genre,
            @Param("instrument") String instrument,
            @Param("musicalKey") String musicalKey,
            @Param("bpmMin") Double bpmMin,
            @Param("bpmMax") Double bpmMax,
            @Param("isLoop") Boolean isLoop,
            Pageable pageable);

    @Query("SELECT DISTINCT s.genre FROM Sample s WHERE s.genre IS NOT NULL ORDER BY s.genre")
    List<String> findAllGenres();

    @Query("SELECT DISTINCT s.instrument FROM Sample s WHERE s.instrument IS NOT NULL ORDER BY s.instrument")
    List<String> findAllInstruments();
}
