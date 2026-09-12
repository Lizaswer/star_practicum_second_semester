package com.recruitspeakers.app.service;

import com.recruitspeakers.app.domain.Conference;
import com.recruitspeakers.app.repository.ConferenceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.StreamSupport;

@Service
public class ConferenceService {

    private final ConferenceRepository repo;

    public ConferenceService(ConferenceRepository repo) {
        this.repo = repo;
    }

    public Conference createConference(String title,
                                       String description,
                                       LocalDate startDate,
                                       LocalDate endDate,
                                       String location,
                                       Long organizerId,
                                       String venueType) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start and end dates are required"
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (venueType == null || venueType.isBlank()) {
            throw new IllegalArgumentException(
                    "Venue type is required"
            );
        }

        if (!venueType.equalsIgnoreCase("internal")
                && !venueType.equalsIgnoreCase("external")) {

            throw new IllegalArgumentException(
                    "Venue type must be internal or external"
            );
        }

        String qrToken = UUID.randomUUID().toString();

        Conference conf = new Conference(
                null,
                title,
                description,
                startDate,
                endDate,
                location,
                organizerId,
                venueType.toLowerCase(),
                qrToken
        );

        return repo.save(conf);
    }

    public Conference getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Conference not found: " + id
                        )
                );
    }

    public List<Conference> getAll() {
        return StreamSupport
                .stream(repo.findAll().spliterator(), false)
                .toList();
    }
}