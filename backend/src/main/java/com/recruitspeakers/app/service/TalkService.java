package com.recruitspeakers.app.service;

import com.recruitspeakers.app.domain.Talk;
import com.recruitspeakers.app.domain.User;
import com.recruitspeakers.app.repository.ConferenceRepository;
import com.recruitspeakers.app.repository.TalkRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class TalkService {

    private static final String STATUS_PROPOSED = "PROPOSED";
    private static final String STATUS_ACCEPTED = "ACCEPTED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final String STATUS_DONE = "DONE";

    private static final String ROLE_SPEAKER = "SPEAKER";

    private final TalkRepository repo;
    private final ConferenceRepository conferenceRepository;
    private final UserRepository userRepository;

    public TalkService(
            TalkRepository repo,
            ConferenceRepository conferenceRepository,
            UserRepository userRepository
    ) {
        this.repo = repo;
        this.conferenceRepository = conferenceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Создание нового доклада.
     *
     * Новый доклад всегда получает статус PROPOSED.
     */
    public Talk createTalk(
            String title,
            String abstractText,
            Long conferenceId,
            Long speakerId
    ) {

        // Проверяем название
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        // Проверяем конференцию
        if (conferenceId == null) {
            throw new IllegalArgumentException("conferenceId is required");
        }

        // Проверяем спикера
        if (speakerId == null) {
            throw new IllegalArgumentException("speakerId is required");
        }

        // Проверяем, существует ли конференция
        if (!conferenceRepository.existsById(conferenceId)) {
            throw new IllegalArgumentException(
                    "Conference not found: " + conferenceId
            );
        }

        // Получаем пользователя
        User speaker = userRepository.findById(speakerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Speaker not found: " + speakerId
                ));

        // Пользователь должен иметь роль SPEAKER
        if (!ROLE_SPEAKER.equalsIgnoreCase(speaker.getRole())) {
            throw new IllegalArgumentException(
                    "User " + speakerId + " is not a speaker"
            );
        }

        // Новый доклад всегда создаём со статусом PROPOSED
        Talk talk = new Talk(
                null,
                title,
                abstractText,
                STATUS_PROPOSED,
                conferenceId,
                speakerId
        );

        return repo.save(talk);
    }

    /**
     * Получить доклад по ID.
     */
    public Talk getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Talk not found: " + id
                        )
                );
    }

    /**
     * Получить все доклады.
     */
    public List<Talk> getAll() {
        return StreamSupport
                .stream(repo.findAll().spliterator(), false)
                .toList();
    }

    /**
     * Получить доклады конкретной конференции.
     */
    public List<Talk> getByConference(Long conferenceId) {

        if (!conferenceRepository.existsById(conferenceId)) {
            throw new NoSuchElementException(
                    "Conference not found: " + conferenceId
            );
        }

        return repo.findByConferenceId(conferenceId);
    }

    /**
     * Получить доклады конкретного спикера.
     */
    public List<Talk> getBySpeaker(Long speakerId) {

        User speaker = userRepository.findById(speakerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Speaker not found: " + speakerId
                ));

        if (!ROLE_SPEAKER.equalsIgnoreCase(speaker.getRole())) {
            throw new IllegalArgumentException(
                    "User " + speakerId + " is not a speaker"
            );
        }

        return repo.findBySpeakerId(speakerId);
    }

    /**
     * Изменить статус доклада.
     */
    public Talk updateStatus(Long id, String newStatus) {

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Status is required");
        }

        String status = newStatus.toUpperCase();

        if (!isValidStatus(status)) {
            throw new IllegalArgumentException(
                    "Invalid status. Allowed values: " +
                            "PROPOSED, ACCEPTED, REJECTED, DONE"
            );
        }

        Talk talk = getById(id);

        talk.setStatus(status);

        return repo.save(talk);
    }

    /**
     * Проверка допустимого статуса.
     */
    private boolean isValidStatus(String status) {
        return STATUS_PROPOSED.equals(status)
                || STATUS_ACCEPTED.equals(status)
                || STATUS_REJECTED.equals(status)
                || STATUS_DONE.equals(status);
    }
}