package com.recruitspeakers.app.service;

import com.recruitspeakers.app.api.CreateEvaluationRequest;
import com.recruitspeakers.app.domain.Evaluation;
import com.recruitspeakers.app.repository.EvaluationRepository;
import com.recruitspeakers.app.repository.PerformanceRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class EvaluationService {

    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 5;
    private static final int MAX_COMMENT_LENGTH = 1000;

    private final EvaluationRepository evaluationRepository;
    private final PerformanceRepository performanceRepository;
    private final UserRepository userRepository;

    public EvaluationService(
            EvaluationRepository evaluationRepository,
            PerformanceRepository performanceRepository,
            UserRepository userRepository
    ) {
        this.evaluationRepository = evaluationRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Создать оценку выступления.
     *
     * evaluatorId берётся из JWT в контроллере,
     * а не из JSON-запроса.
     */
    public Evaluation createEvaluation(
            CreateEvaluationRequest request,
            Long evaluatorId
    ) {

        // ============================================================
        // ОБЯЗАТЕЛЬНЫЕ ПОЛЯ
        // ============================================================

        if (request == null) {
            throw new IllegalArgumentException(
                    "Evaluation request is required"
            );
        }

        if (request.performanceId() == null) {
            throw new IllegalArgumentException(
                    "performanceId is required"
            );
        }

        if (evaluatorId == null) {
            throw new IllegalArgumentException(
                    "evaluatorId is required"
            );
        }

        // ============================================================
        // ПРОВЕРЯЕМ PERFORMANCE
        // ============================================================

        if (!performanceRepository.existsById(
                request.performanceId()
        )) {
            throw new NoSuchElementException(
                    "Performance not found: "
                            + request.performanceId()
            );
        }

        // ============================================================
        // ПРОВЕРЯЕМ ПОЛЬЗОВАТЕЛЯ
        // ============================================================

        if (!userRepository.existsById(evaluatorId)) {
            throw new NoSuchElementException(
                    "Evaluator not found: "
                            + evaluatorId
            );
        }

        // ============================================================
        // ПРОВЕРЯЕМ ОЦЕНКИ 1–5
        // ============================================================

        validateScore(
                "scoreStructure",
                request.scoreStructure()
        );

        validateScore(
                "scoreExpertise",
                request.scoreExpertise()
        );

        validateScore(
                "scoreDelivery",
                request.scoreDelivery()
        );

        validateScore(
                "scoreAudience",
                request.scoreAudience()
        );

        validateScore(
                "scoreMaterials",
                request.scoreMaterials()
        );

        // ============================================================
        // RECOMMEND
        // ============================================================

        if (request.recommend() == null) {
            throw new IllegalArgumentException(
                    "recommend is required"
            );
        }

        // ============================================================
        // COMMENT
        // ============================================================

        if (request.comment() != null &&
                request.comment().length() > MAX_COMMENT_LENGTH) {

            throw new IllegalArgumentException(
                    "Comment must not exceed "
                            + MAX_COMMENT_LENGTH
                            + " characters"
            );
        }

        // ============================================================
        // ЗАПРЕТ ПОВТОРНОЙ ОЦЕНКИ
        // ============================================================

        boolean alreadyEvaluated =
                evaluationRepository
                        .existsByPerformanceIdAndEvaluatorId(
                                request.performanceId(),
                                evaluatorId
                        );

        if (alreadyEvaluated) {
            throw new IllegalArgumentException(
                    "User " + evaluatorId
                            + " has already evaluated performance "
                            + request.performanceId()
            );
        }

        // ============================================================
        // СОЗДАЁМ EVALUATION
        // ============================================================

        Evaluation evaluation = new Evaluation();

        evaluation.setPerformanceId(
                request.performanceId()
        );

        evaluation.setEvaluatorId(
                evaluatorId
        );

        evaluation.setScoreStructure(
                request.scoreStructure()
        );

        evaluation.setScoreExpertise(
                request.scoreExpertise()
        );

        evaluation.setScoreDelivery(
                request.scoreDelivery()
        );

        evaluation.setScoreAudience(
                request.scoreAudience()
        );

        evaluation.setScoreMaterials(
                request.scoreMaterials()
        );

        evaluation.setRecommend(
                request.recommend()
        );

        evaluation.setComment(
                request.comment()
        );

        evaluation.setCreatedAt(
                LocalDateTime.now()
        );

        return evaluationRepository.save(evaluation);
    }

    /**
     * Получить оценку по ID.
     */
    public Evaluation getById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Evaluation id is required"
            );
        }

        return evaluationRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Evaluation not found: " + id
                        )
                );
    }

    /**
     * Получить все оценки.
     */
    public List<Evaluation> getAll() {

        return StreamSupport
                .stream(
                        evaluationRepository
                                .findAll()
                                .spliterator(),
                        false
                )
                .toList();
    }

    /**
     * Получить все оценки конкретного выступления.
     */
    public List<Evaluation> getByPerformanceId(
            Long performanceId
    ) {

        if (performanceId == null) {
            throw new IllegalArgumentException(
                    "performanceId is required"
            );
        }

        if (!performanceRepository.existsById(
                performanceId
        )) {
            throw new NoSuchElementException(
                    "Performance not found: "
                            + performanceId
            );
        }

        return evaluationRepository
                .findByPerformanceId(performanceId);
    }

    /**
     * Получить все оценки,
     * выставленные конкретным пользователем.
     */
    public List<Evaluation> getByEvaluatorId(
            Long evaluatorId
    ) {

        if (evaluatorId == null) {
            throw new IllegalArgumentException(
                    "evaluatorId is required"
            );
        }

        if (!userRepository.existsById(evaluatorId)) {
            throw new NoSuchElementException(
                    "Evaluator not found: "
                            + evaluatorId
            );
        }

        return evaluationRepository
                .findByEvaluatorId(evaluatorId);
    }

    /**
     * Удалить оценку.
     */
    public void delete(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Evaluation id is required"
            );
        }

        if (!evaluationRepository.existsById(id)) {
            throw new NoSuchElementException(
                    "Evaluation not found: " + id
            );
        }

        evaluationRepository.deleteById(id);
    }

    /**
     * Проверка одного критерия оценки.
     *
     * Допустимое значение: от 1 до 5 включительно.
     */
    private void validateScore(
            String fieldName,
            Integer score
    ) {

        if (score == null) {
            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }

        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                    fieldName
                            + " must be between "
                            + MIN_SCORE
                            + " and "
                            + MAX_SCORE
            );
        }
    }
}