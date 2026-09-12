package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.SpeakerTopic;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpeakerTopicRepository extends CrudRepository<SpeakerTopic, Long> {

    List<SpeakerTopic> findBySpeakerId(Long speakerId);
}