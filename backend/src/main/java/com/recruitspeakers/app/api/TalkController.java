package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.Talk;
import com.recruitspeakers.app.service.TalkService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talks")
public class TalkController {

    private final TalkService service;

    public TalkController(TalkService service) {
        this.service = service;
    }

    /**
     * Создание нового доклада.
     *
     * POST /talks
     */
    @PostMapping
    public ResponseEntity<Talk> create(@RequestBody CreateTalkRequest req) {

        Talk created = service.createTalk(
                req.title(),
                req.abstractText(),
                req.conferenceId(),
                req.speakerId()
        );

        return ResponseEntity.ok(created);
    }

    /**
     * Получить доклад по ID.
     *
     * GET /talks/1
     */
    @GetMapping("/{id}")
    public Talk get(@PathVariable Long id) {
        return service.getById(id);
    }

    /**
     * Получить список докладов.
     *
     * GET /talks
     * GET /talks?conferenceId=1
     * GET /talks?speakerId=14
     */
    @GetMapping
    public List<Talk> list(
            @RequestParam(required = false) Long conferenceId,
            @RequestParam(required = false) Long speakerId
    ) {

        if (conferenceId != null) {
            return service.getByConference(conferenceId);
        }

        if (speakerId != null) {
            return service.getBySpeaker(speakerId);
        }

        return service.getAll();
    }

    /**
     * Изменение статуса доклада.
     *
     * PATCH /talks/1/status?status=ACCEPTED
     */
    @PatchMapping("/{id}/status")
    public Talk updateStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        return service.updateStatus(id, status);
    }
}