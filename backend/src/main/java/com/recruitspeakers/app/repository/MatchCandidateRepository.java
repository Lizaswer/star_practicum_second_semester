package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.MatchCandidate;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MatchCandidateRepository
        extends CrudRepository<MatchCandidate, Long> {

    /**
     * Все кандидаты для конкретного выступления,
     * отсортированные от лучшего совпадения к худшему.
     */
    List<MatchCandidate> findByPerformanceIdOrderByScoreDesc(
            Long performanceId
    );

    /**
     * Все кандидаты с определённым статусом,
     * отсортированные по score.
     *
     * Пригодится для очереди верификации.
     */
    List<MatchCandidate> findByStatusIgnoreCaseOrderByScoreDesc(
            String status
    );

    /**
     * Проверяем, существует ли уже такой кандидат
     * для конкретного выступления.
     */
    boolean existsByPerformanceIdAndSpeakerId(
            Long performanceId,
            Long speakerId
    );
}