package com.recruitspeakers.app.service;

import com.recruitspeakers.app.domain.Speaker;
import com.recruitspeakers.app.repository.SpeakerRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class SpeakerService {

    private static final String ROLE_SPEAKER = "SPEAKER";

    private final SpeakerRepository speakerRepository;
    private final UserRepository userRepository;

    public SpeakerService(
            SpeakerRepository speakerRepository,
            UserRepository userRepository
    ) {
        this.speakerRepository = speakerRepository;
        this.userRepository = userRepository;
    }

    /**
     * Создать профиль спикера
     * для уже существующего пользователя.
     */
    public Speaker createSpeaker(
            Long userId,
            String city,
            String position,
            Integer externalTalksCount,
            Double nps,
            String potential,
            Boolean promotionCandidate
    ) {

        // Проверяем userId
        if (userId == null) {
            throw new IllegalArgumentException(
                    "userId is required"
            );
        }

        // Ищем пользователя
        var user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "User not found: " + userId
                        )
                );

        // Пользователь должен иметь роль SPEAKER
        if (!ROLE_SPEAKER.equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                    "User " + userId + " is not a speaker"
            );
        }

        // У одного пользователя не должно быть
        // двух профилей спикера
        if (!speakerRepository.findByUserId(userId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Speaker profile already exists for user: "
                            + userId
            );
        }

        // Создаём профиль спикера
        Speaker speaker = new Speaker(
                null,
                userId,
                city,
                position,
                externalTalksCount,
                nps,
                potential,
                promotionCandidate != null
                        ? promotionCandidate
                        : false
        );

        speaker.setIsVerified(false);
        speaker.setCreatedAt(java.time.LocalDateTime.now());
        return speakerRepository.save(speaker);
    }

    /**
     * Получить спикера по ID его профиля.
     */
    public Speaker getById(Long id) {

        return speakerRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Speaker not found: " + id
                        )
                );
    }

    /**
     * Получить профиль спикера
     * по ID пользователя.
     */
    public Speaker getByUserId(Long userId) {

        return speakerRepository.findByUserId(userId)
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Speaker profile not found for user: "
                                        + userId
                        )
                );
    }

    /**
     * Получить всех спикеров.
     */
    public List<Speaker> getAll() {

        return StreamSupport
                .stream(
                        speakerRepository.findAll().spliterator(),
                        false
                )
                .toList();
    }

    /**
     * Получить спикеров с фильтрами.
     *
     * Поддерживаются:
     * - минимальный NPS;
     * - город;
     * - потенциал;
     * - кандидат на продвижение.
     */
    public List<Speaker> getSpeakers(
            Double minNps,
            String city,
            String potential,
            Boolean promotionCandidate
    ) {

        List<Speaker> speakers;

        if (minNps != null) {
            speakers = speakerRepository
                    .findByNpsGreaterThanEqual(minNps);
        } else {
            speakers = getAll();
        }

        return speakers.stream()

                // Фильтр по городу
                .filter(speaker ->
                        city == null ||
                                (
                                        speaker.getCity() != null &&
                                                speaker.getCity()
                                                        .equalsIgnoreCase(city)
                                )
                )

                // Фильтр по potential
                .filter(speaker ->
                        potential == null ||
                                (
                                        speaker.getPotential() != null &&
                                                speaker.getPotential()
                                                        .equalsIgnoreCase(potential)
                                )
                )

                // Фильтр по promotionCandidate
                .filter(speaker ->
                        promotionCandidate == null ||
                                (
                                        speaker.getPromotionCandidate() != null &&
                                                speaker.getPromotionCandidate()
                                                        .equals(promotionCandidate)
                                )
                )

                .toList();
    }

    /**
     * Удалить профиль спикера.
     */
    public void delete(Long id) {

        if (!speakerRepository.existsById(id)) {
            throw new NoSuchElementException(
                    "Speaker not found: " + id
            );
        }

        speakerRepository.deleteById(id);
    }
}