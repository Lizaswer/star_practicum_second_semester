package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.Media;
import com.recruitspeakers.app.service.MediaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/media","/api/media"})
public class MediaController {

    private final MediaService mediaService;

    public MediaController(
            MediaService mediaService
    ) {
        this.mediaService = mediaService;
    }

    /**
     * Создать материал для выступления.
     *
     * POST /media
     */
    @PostMapping
    public ResponseEntity<Media> create(
            @RequestBody CreateMediaRequest request
    ) {

        Media created = mediaService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    /**
     * Получить все материалы.
     *
     * GET /media
     */
    @GetMapping
    public List<Media> getAll(@RequestParam(required=false) String q,
        @RequestParam(required=false) String mediaType,@RequestParam(required=false) Long performanceId) {
        return mediaService.getAll().stream()
            .filter(m->performanceId==null || performanceId.equals(m.getPerformanceId()))
            .filter(m->mediaType==null || mediaType.equalsIgnoreCase(m.getMediaType()))
            .filter(m->q==null || (m.getTitle()!=null && m.getTitle().toLowerCase(java.util.Locale.ROOT).contains(q.toLowerCase(java.util.Locale.ROOT))))
            .toList();
    }

    /**
     * Получить материал по ID.
     *
     * GET /media/{id}
     */
    @GetMapping("/{id}")
    public Media getById(
            @PathVariable Long id
    ) {

        return mediaService.getById(id);
    }

    /**
     * Получить все материалы
     * конкретного выступления.
     *
     * GET /media/performance/{performanceId}
     */
    @GetMapping("/performance/{performanceId}")
    public List<Media> getByPerformance(
            @PathVariable Long performanceId
    ) {

        return mediaService
                .getByPerformanceId(performanceId);
    }

    /**
     * Получить материалы конкретного типа
     * для указанного выступления.
     *
     * Например:
     *
     * GET /media/performance/2/type/video
     */
    @GetMapping(
            "/performance/{performanceId}/type/{mediaType}"
    )
    public List<Media> getByPerformanceAndType(
            @PathVariable Long performanceId,
            @PathVariable String mediaType
    ) {

        return mediaService
                .getByPerformanceIdAndMediaType(
                        performanceId,
                        mediaType
                );
    }

    /**
     * Удалить материал.
     *
     * DELETE /media/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        mediaService.delete(id);

        return ResponseEntity.noContent().build();
    }
}