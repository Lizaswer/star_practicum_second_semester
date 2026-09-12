package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.SpeakerTopic;
import com.recruitspeakers.app.service.SpeakerTopicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/speaker-topics","/api/speaker-topics"})
public class SpeakerTopicController {

    private final SpeakerTopicService service;

    public SpeakerTopicController(SpeakerTopicService service) {
        this.service = service;
    }

    /**
     * Создать тему спикера.
     *
     * POST /speaker-topics
     *
     * {
     *     "speakerId": 14,
     *     "topic": "Backend"
     * }
     */
    @PostMapping
    public ResponseEntity<SpeakerTopic> create(
            @RequestBody CreateSpeakerTopicRequest request
    ) {
        SpeakerTopic created = service.createTopic(
                request.speakerId(),
                request.topic()
        );

        return ResponseEntity.ok(created);
    }

    /**
     * Получить все темы конкретного спикера.
     *
     * GET /speaker-topics/speaker/14
     */
    @GetMapping("/speaker/{speakerId}")
    public List<SpeakerTopic> getBySpeaker(
            @PathVariable Long speakerId
    ) {
        return service.getBySpeaker(speakerId);
    }

    /**
     * Получить все темы всех спикеров.
     *
     * GET /speaker-topics
     */
    @GetMapping
    public List<SpeakerTopic> getAll() {
        return service.getAll();
    }

    /**
     * Удалить тему.
     *
     * DELETE /speaker-topics/1
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}