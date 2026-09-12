package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.Speaker;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpeakerRepository extends CrudRepository<Speaker, Long> {

    List<Speaker> findByUserId(Long userId);

    List<Speaker> findByNpsGreaterThanEqual(Double nps);

    List<Speaker> findByCityIgnoreCase(String city);

    List<Speaker> findByPotentialIgnoreCase(String potential);

    List<Speaker> findByPromotionCandidate(Boolean promotionCandidate);
}