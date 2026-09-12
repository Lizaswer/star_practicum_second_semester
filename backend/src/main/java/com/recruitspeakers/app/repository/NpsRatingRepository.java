package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.NpsRating;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NpsRatingRepository
        extends CrudRepository<NpsRating, Long> {

    /**
     * Получить все NPS-оценки
     * конкретного выступления.
     */
    List<NpsRating> findByPerformanceId(Long performanceId);
}