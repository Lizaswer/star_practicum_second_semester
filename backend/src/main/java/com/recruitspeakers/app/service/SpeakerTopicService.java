package com.recruitspeakers.app.service;

import com.recruitspeakers.app.domain.SpeakerTopic;
import com.recruitspeakers.app.repository.SpeakerTopicRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class SpeakerTopicService {

    private final SpeakerTopicRepository topicRepository;
    private final UserRepository userRepository;

    public SpeakerTopicService(
            SpeakerTopicRepository topicRepository,
            UserRepository userRepository
    ) {
        this.topicRepository = topicRepository;
        this.userRepository = userRepository;
    }

    public SpeakerTopic createTopic(Long speakerId, String topic) {

        if (speakerId == null) {
            throw new IllegalArgumentException("speakerId is required");
        }

        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("topic is required");
        }

        userRepository.findById(speakerId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Speaker not found: " + speakerId
                        )
                );

        SpeakerTopic speakerTopic = new SpeakerTopic(
                null,
                speakerId,
                topic
        );

        return topicRepository.save(speakerTopic);
    }

    public List<SpeakerTopic> getBySpeaker(Long speakerId) {

        userRepository.findById(speakerId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Speaker not found: " + speakerId
                        )
                );

        return topicRepository.findBySpeakerId(speakerId);
    }

    public List<SpeakerTopic> getAll() {
        return StreamSupport
                .stream(topicRepository.findAll().spliterator(), false)
                .toList();
    }

    public void delete(Long id) {

        if (!topicRepository.existsById(id)) {
            throw new NoSuchElementException(
                    "Speaker topic not found: " + id
            );
        }

        topicRepository.deleteById(id);
    }
}