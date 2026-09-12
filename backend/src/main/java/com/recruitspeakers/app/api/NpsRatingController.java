package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.NpsRating;
import com.recruitspeakers.app.service.NpsRatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nps")
public class NpsRatingController {

    private final NpsRatingService npsRatingService;

    public NpsRatingController(
            NpsRatingService npsRatingService
    ) {
        this.npsRatingService = npsRatingService;
    }

    /**
     * Создать анонимную NPS-оценку.
     *
     * POST /api/nps
     *
     * Этот endpoint должен быть доступен
     * без JWT-токена.
     */
    @PostMapping
    public ResponseEntity<NpsRating> create(
            @RequestBody CreateNpsRatingRequest request
    ) {

        NpsRating created =
                npsRatingService.create(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(created);
    }

    /**
     * Получить все NPS-оценки.
     *
     * GET /api/nps
     */
    @GetMapping
    public List<NpsRating> getAll() {

        return npsRatingService.getAll();
    }

    /**
     * Получить конкретную NPS-оценку.
     *
     * GET /api/nps/{id}
     */
    @GetMapping("/{id}")
    public NpsRating getById(
            @PathVariable Long id
    ) {

        return npsRatingService.getById(id);
    }

    /**
     * Получить все NPS-оценки
     * конкретного выступления.
     *
     * GET /api/nps/performance/{performanceId}
     */
    @GetMapping("/performance/{performanceId}")
    public List<NpsRating> getByPerformance(
            @PathVariable Long performanceId
    ) {

        return npsRatingService
                .getByPerformanceId(performanceId);
    }

    /**
     * Удалить NPS-оценку.
     *
     * DELETE /api/nps/{id}
     *
     * Ограничение прав настроим
     * через SecurityConfig.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        npsRatingService.delete(id);

        return ResponseEntity.noContent().build();
    }
}