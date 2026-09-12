package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.Evaluation;
import com.recruitspeakers.app.service.EvaluationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/evaluations","/api/evaluations"})
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(
            EvaluationService evaluationService
    ) {
        this.evaluationService = evaluationService;
    }

    /**
     * Создать оценку выступления.
     *
     * evaluatorId берётся из JWT.
     *
     * POST /evaluations
     */
    @PostMapping
    public ResponseEntity<Evaluation> createEvaluation(
            @RequestBody CreateEvaluationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        if (jwt == null) {
            throw new IllegalArgumentException(
                    "Authenticated user is required"
            );
        }

        Long evaluatorId;

        try {
            evaluatorId = Long.valueOf(
                    jwt.getSubject()
            );
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid user id in JWT"
            );
        }

        Evaluation created =
                evaluationService.createEvaluation(
                        request,
                        evaluatorId
                );

        return ResponseEntity.ok(created);
    }

    /**
     * Получить все оценки.
     *
     * GET /evaluations
     */
    @GetMapping
    public List<Evaluation> getAllEvaluations() {

        return evaluationService.getAll();
    }

    /**
     * Получить оценку по её ID.
     *
     * GET /evaluations/{id}
     */
    @GetMapping("/{id}")
    public Evaluation getEvaluation(
            @PathVariable Long id
    ) {

        return evaluationService.getById(id);
    }

    /**
     * Получить все оценки конкретного выступления.
     *
     * GET /evaluations/performance/{performanceId}
     */
    @GetMapping("/performance/{performanceId}")
    public List<Evaluation> getByPerformance(
            @PathVariable Long performanceId
    ) {

        return evaluationService
                .getByPerformanceId(performanceId);
    }

    /**
     * Получить все оценки,
     * выставленные конкретным пользователем.
     *
     * GET /evaluations/evaluator/{evaluatorId}
     */
    @GetMapping("/evaluator/{evaluatorId}")
    public List<Evaluation> getByEvaluator(
            @PathVariable Long evaluatorId
    ) {

        return evaluationService
                .getByEvaluatorId(evaluatorId);
    }

    /**
     * Удалить оценку.
     *
     * DELETE /evaluations/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvaluation(
            @PathVariable Long id
    ) {

        evaluationService.delete(id);

        return ResponseEntity.noContent().build();
    }
}