package com.recruitspeakers.app.api;

import com.recruitspeakers.app.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService
    ) {
        this.dashboardService = dashboardService;
    }

    // ============================================================
    // RATING
    // ============================================================

    /**
     * Рейтинг спикеров.
     *
     * GET /api/dashboard/rating
     */
    @GetMapping("/rating")
    public List<DashboardRatingDto> getRating() {

        return dashboardService.getRating();
    }

    // ============================================================
    // BLIND SPOTS
    // ============================================================

    /**
     * Зоны, в которых недостаточно выступлений.
     *
     * GET /api/dashboard/blind-spots
     */
    @GetMapping("/blind-spots")
    public List<DashboardBlindSpotDto> getBlindSpots() {

        return dashboardService.getBlindSpots();
    }

    // ============================================================
    // CANDIDATES
    // ============================================================

    /**
     * Кандидаты на продвижение.
     *
     * GET /api/dashboard/candidates
     */
    @GetMapping("/candidates")
    public List<DashboardCandidateDto> getCandidates() {

        return dashboardService.getCandidates();
    }
}