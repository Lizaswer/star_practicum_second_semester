package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.Media;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediaRepository extends CrudRepository<Media, Long> {

    /**
     * Получить все материалы,
     * связанные с конкретным выступлением.
     */
    List<Media> findByPerformanceId(Long performanceId);

    /**
     * Получить материалы конкретного типа
     * для указанного выступления.
     */
    List<Media> findByPerformanceIdAndMediaTypeIgnoreCase(
            Long performanceId,
            String mediaType
    );
}