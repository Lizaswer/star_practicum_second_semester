package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.Conference;
import com.recruitspeakers.app.service.ConferenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping({"/conferences","/api/events"})
public class ConferenceController {

    private final ConferenceService service;

    public ConferenceController(ConferenceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Conference> create(
            @RequestBody CreateConferenceRequest req) {

        Conference created = service.createConference(
                req.title(),
                req.description(),
                LocalDate.parse(req.startDate()),
                LocalDate.parse(req.endDate()),
                req.location(),
                req.organizerId(),
                req.venueType()
        );

        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public Conference get(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping
    public List<Conference> list() {
        return service.getAll();
    }
}