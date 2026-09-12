package com.recruitspeakers.app.service;

import com.recruitspeakers.app.api.CreateMediaRequest;
import com.recruitspeakers.app.domain.Media;
import com.recruitspeakers.app.repository.MediaRepository;
import com.recruitspeakers.app.repository.PerformanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.StreamSupport;

@Service
public class MediaService {

    private static final Set<String> ALLOWED_MEDIA_TYPES = Set.of(
            "video",
            "slides",
            "article",
            "other"
    );

    private final MediaRepository mediaRepository;
    private final PerformanceRepository performanceRepository;

    public MediaService(
            MediaRepository mediaRepository,
            PerformanceRepository performanceRepository
    ) {
        this.mediaRepository = mediaRepository;
        this.performanceRepository = performanceRepository;
    }

    /**
     * Создать материал для выступления.
     */
    public Media create(CreateMediaRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request is required"
            );
        }

        if (request.performanceId() == null) {
            throw new IllegalArgumentException(
                    "Performance ID is required"
            );
        }

        if (!performanceRepository.existsById(request.performanceId())) {
            throw new NoSuchElementException(
                    "Performance not found: " + request.performanceId()
            );
        }

        if (request.mediaType() == null ||
                request.mediaType().isBlank()) {

            throw new IllegalArgumentException(
                    "Media type is required"
            );
        }

        String normalizedMediaType = request
                .mediaType()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_MEDIA_TYPES.contains(normalizedMediaType)) {
            throw new IllegalArgumentException(
                    "Invalid media type. Allowed values: " +
                            "video, slides, article, other"
            );
        }

        if (request.url() == null ||
                request.url().isBlank()) {

            throw new IllegalArgumentException(
                    "URL is required"
            );
        }

        if (request.title() == null ||
                request.title().isBlank()) {

            throw new IllegalArgumentException(
                    "Title is required"
            );
        }

        PerformanceService.validateUrl(request.url());
        PerformanceService.bounded(request.title(),"title",255);
        Media media = new Media();

        media.setPerformanceId(
                request.performanceId()
        );

        media.setMediaType(
                normalizedMediaType
        );

        media.setUrl(
                request.url().trim()
        );

        media.setTitle(
                request.title().trim()
        );

        media.setCreatedAt(
                LocalDateTime.now()
        );

        return mediaRepository.save(media);
    }

    /**
     * Получить материал по ID.
     */
    public Media getById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Media ID is required"
            );
        }

        return mediaRepository
                .findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Media not found: " + id
                        )
                );
    }

    /**
     * Получить все материалы.
     */
    public List<Media> getAll() {

        return StreamSupport
                .stream(
                        mediaRepository
                                .findAll()
                                .spliterator(),
                        false
                )
                .toList();
    }

    /**
     * Получить все материалы конкретного выступления.
     */
    public List<Media> getByPerformanceId(
            Long performanceId
    ) {

        if (performanceId == null) {
            throw new IllegalArgumentException(
                    "Performance ID is required"
            );
        }

        if (!performanceRepository.existsById(performanceId)) {
            throw new NoSuchElementException(
                    "Performance not found: " + performanceId
            );
        }

        return mediaRepository
                .findByPerformanceId(performanceId);
    }

    /**
     * Получить материалы конкретного типа
     * для указанного выступления.
     */
    public List<Media> getByPerformanceIdAndMediaType(
            Long performanceId,
            String mediaType
    ) {

        if (performanceId == null) {
            throw new IllegalArgumentException(
                    "Performance ID is required"
            );
        }

        if (!performanceRepository.existsById(performanceId)) {
            throw new NoSuchElementException(
                    "Performance not found: " + performanceId
            );
        }

        if (mediaType == null ||
                mediaType.isBlank()) {

            throw new IllegalArgumentException(
                    "Media type is required"
            );
        }

        String normalizedMediaType = mediaType
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_MEDIA_TYPES.contains(normalizedMediaType)) {
            throw new IllegalArgumentException(
                    "Invalid media type. Allowed values: " +
                            "video, slides, article, other"
            );
        }

        return mediaRepository
                .findByPerformanceIdAndMediaTypeIgnoreCase(
                        performanceId,
                        normalizedMediaType
                );
    }

    /**
     * Удалить материал.
     */
    public void delete(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Media ID is required"
            );
        }

        if (!mediaRepository.existsById(id)) {
            throw new NoSuchElementException(
                    "Media not found: " + id
            );
        }

        mediaRepository.deleteById(id);
    }
}