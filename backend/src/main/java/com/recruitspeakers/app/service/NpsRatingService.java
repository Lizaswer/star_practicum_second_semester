package com.recruitspeakers.app.service;

import com.recruitspeakers.app.api.CreateNpsRatingRequest;
import com.recruitspeakers.app.domain.NpsRating;
import com.recruitspeakers.app.repository.NpsRatingRepository;
import com.recruitspeakers.app.repository.PerformanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class NpsRatingService {

    private final NpsRatingRepository npsRatingRepository;
    private final PerformanceRepository performanceRepository;

    public NpsRatingService(
            NpsRatingRepository npsRatingRepository,
            PerformanceRepository performanceRepository
    ) {
        this.npsRatingRepository = npsRatingRepository;
        this.performanceRepository = performanceRepository;
    }

    /**
     * Создать NPS-оценку выступления.
     *
     * NPS является анонимным:
     * evaluatorId здесь отсутствует.
     */
    public NpsRating create(CreateNpsRatingRequest request) {

        // ========================================================
        // PERFORMANCE ID
        // ========================================================

        if (request.performanceId() == null) {
            throw new IllegalArgumentException(
                    "performanceId is required"
            );
        }

        // Проверяем существование выступления.
        if (!performanceRepository.existsById(request.performanceId())) {
            throw new NoSuchElementException(
                    "Performance not found: "
                            + request.performanceId()
            );
        }

        if (!"verified".equals(performanceRepository.findById(request.performanceId()).orElseThrow().getStatus())) {
            throw new com.recruitspeakers.app.error.ConflictException("NPS is available only for verified performances");
        }
        // ========================================================
        // SCORE
        // ========================================================

        if (request.score() == null) {
            throw new IllegalArgumentException(
                    "score is required"
            );
        }

        if (request.score() < 0 || request.score() > 10) {
            throw new IllegalArgumentException(
                    "score must be between 0 and 10"
            );
        }

        // ========================================================
        // COMMENT
        // ========================================================

        if (request.comment() != null
                && request.comment().length() > 1000) {

            throw new IllegalArgumentException(
                    "comment must not exceed 1000 characters"
            );
        }

        // ========================================================
        // CREATE NPS RATING
        // ========================================================

        NpsRating rating = new NpsRating();

        rating.setPerformanceId(request.performanceId());
        rating.setScore(request.score());
        rating.setComment(request.comment());
        rating.setCreatedAt(LocalDateTime.now());

        return npsRatingRepository.save(rating);
    }

    /**
     * Получить NPS-оценку по ID.
     */
    public NpsRating getById(Long id) {

        return npsRatingRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "NPS rating not found: " + id
                        )
                );
    }

    /**
     * Получить все NPS-оценки.
     */
    public List<NpsRating> getAll() {

        return StreamSupport
                .stream(
                        npsRatingRepository
                                .findAll()
                                .spliterator(),
                        false
                )
                .toList();
    }

    /**
     * Получить все NPS-оценки
     * конкретного выступления.
     */
    public List<NpsRating> getByPerformanceId(
            Long performanceId
    ) {

        if (!performanceRepository.existsById(performanceId)) {
            throw new NoSuchElementException(
                    "Performance not found: "
                            + performanceId
            );
        }

        return npsRatingRepository
                .findByPerformanceId(performanceId);
    }

    /**
     * Удалить NPS-оценку.
     *
     * Доступ к этому методу позднее
     * ограничим через SecurityConfig.
     */
    public void delete(Long id) {

        if (!npsRatingRepository.existsById(id)) {
            throw new NoSuchElementException(
                    "NPS rating not found: " + id
            );
        }

        npsRatingRepository.deleteById(id);
    }
}