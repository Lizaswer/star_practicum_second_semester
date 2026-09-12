package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.Evaluation;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationRepository extends CrudRepository<Evaluation, Long> {

    /**
     * Получить все оценки конкретного выступления.
     */
    List<Evaluation> findByPerformanceId(Long performanceId);

    /**
     * Получить все оценки, выставленные конкретным пользователем.
     */
    List<Evaluation> findByEvaluatorId(Long evaluatorId);

    /**
     * Проверить, выставлял ли пользователь уже оценку
     * конкретному выступлению.
     */
    boolean existsByPerformanceIdAndEvaluatorId(
            Long performanceId,
            Long evaluatorId
    );
}