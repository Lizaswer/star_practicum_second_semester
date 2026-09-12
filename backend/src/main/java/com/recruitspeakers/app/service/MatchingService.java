package com.recruitspeakers.app.service;

import com.recruitspeakers.app.api.MatchRequest;
import com.recruitspeakers.app.domain.MatchCandidate;
import com.recruitspeakers.app.domain.User;
import com.recruitspeakers.app.repository.MatchCandidateRepository;
import com.recruitspeakers.app.repository.PerformanceRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class MatchingService {

    /**
     * Минимальный процент совпадения,
     * при котором пользователь считается кандидатом.
     */
    private static final double MATCH_THRESHOLD = 85.0;

    private static final String ROLE_SPEAKER = "SPEAKER";
    private static final String STATUS_PENDING = "pending";

    private final MatchCandidateRepository matchCandidateRepository;
    private final PerformanceRepository performanceRepository;
    private final UserRepository userRepository;

    public MatchingService(
            MatchCandidateRepository matchCandidateRepository,
            PerformanceRepository performanceRepository,
            UserRepository userRepository
    ) {
        this.matchCandidateRepository = matchCandidateRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Выполнить fuzzy matching имени спикера.
     *
     * Алгоритм:
     *
     * 1. Проверяем Performance.
     * 2. Получаем всех пользователей с ролью SPEAKER.
     * 3. Сравниваем имя из запроса с именем каждого спикера.
     * 4. Оставляем совпадения >= 85%.
     * 5. Создаём MatchCandidate со статусом pending.
     * 6. НЕ изменяем speakerId в Performance автоматически.
     * 7. Возвращаем кандидатов по убыванию score.
     */
    @org.springframework.transaction.annotation.Transactional
    public List<MatchCandidate> match(
            MatchRequest request
    ) {

        // ========================================================
        // REQUEST
        // ========================================================

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request is required"
            );
        }

        // ========================================================
        // PERFORMANCE
        // ========================================================

        if (request.performanceId() == null) {
            throw new IllegalArgumentException(
                    "Performance ID is required"
            );
        }

        if (!performanceRepository.existsById(
                request.performanceId()
        )) {
            throw new java.util.NoSuchElementException(
                    "Performance not found: "
                            + request.performanceId()
            );
        }

        // ========================================================
        // SPEAKER NAME
        // ========================================================

        if (request.speakerName() == null ||
                request.speakerName().isBlank()) {

            throw new IllegalArgumentException(
                    "Speaker name is required"
            );
        }

        var locked = performanceRepository.findByIdForUpdate(request.performanceId()).orElseThrow();
        if (!PerformanceStatusTransition.isPending(locked.getStatus()))
            throw new com.recruitspeakers.app.error.ConflictException("Cannot match a finalized performance");
        if (request.speakerName().length() > 255) throw new IllegalArgumentException("Speaker name is too long");
        String requestedName =
                normalizeName(request.speakerName());

        if (requestedName.isBlank()) {
            throw new IllegalArgumentException(
                    "Speaker name is required"
            );
        }

        // ========================================================
        // SPEAKERS
        // ========================================================

        List<User> speakers =
                userRepository.findByRole(ROLE_SPEAKER);

        // ========================================================
        // MATCHING
        // ========================================================

        for (User speaker : speakers) {

            if (speaker.getId() == null) {
                continue;
            }

            if (speaker.getName() == null ||
                    speaker.getName().isBlank()) {
                continue;
            }

            String candidateName =
                    normalizeName(speaker.getName());

            double score = calculateSimilarity(
                    requestedName,
                    candidateName
            );

            // Кандидат проходит только при score >= 85%.
            if (score < MATCH_THRESHOLD) {
                continue;
            }

            // Не создаём дубль того же кандидата
            // при повторном запуске matching.
            boolean alreadyExists =
                    matchCandidateRepository
                            .existsByPerformanceIdAndSpeakerId(
                                    request.performanceId(),
                                    speaker.getId()
                            );

            if (alreadyExists) {
                continue;
            }

            MatchCandidate candidate =
                    new MatchCandidate();

            candidate.setPerformanceId(
                    request.performanceId()
            );

            /*
             * В текущей архитектуре проекта speakerId
             * в Performance соответствует users.id
             * пользователя с ролью SPEAKER.
             *
             * Поэтому и MatchCandidate хранит
             * users.id найденного кандидата.
             */
            candidate.setSpeakerId(
                    speaker.getId()
            );

            candidate.setScore(
                    roundScore(score)
            );

            candidate.setReviewedBy(null);
            candidate.setReviewedAt(null);

            candidate.setStatus(
                    STATUS_PENDING
            );

            matchCandidateRepository.save(candidate);
        }

        // ========================================================
        // RESULT
        // ========================================================

        return matchCandidateRepository
                .findByPerformanceIdOrderByScoreDesc(
                        request.performanceId()
                )
                .stream()
                .sorted(
                        Comparator.comparing(
                                MatchCandidate::getScore,
                                Comparator.nullsLast(
                                        Comparator.reverseOrder()
                                )
                        )
                )
                .toList();
    }

    /**
     * Получить кандидатов конкретного Performance.
     */
    public List<MatchCandidate> getCandidates(
            Long performanceId
    ) {

        if (performanceId == null) {
            throw new IllegalArgumentException(
                    "Performance ID is required"
            );
        }

        if (!performanceRepository.existsById(performanceId)) {
            throw new java.util.NoSuchElementException(
                    "Performance not found: "
                            + performanceId
            );
        }

        return matchCandidateRepository
                .findByPerformanceIdOrderByScoreDesc(
                        performanceId
                );
    }

    /**
     * Получить MatchCandidate по ID.
     */
    public MatchCandidate getById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "MatchCandidate ID is required"
            );
        }

        return matchCandidateRepository
                .findById(id)
                .orElseThrow(() ->
                        new java.util.NoSuchElementException(
                                "MatchCandidate not found: " + id
                        )
                );
    }

    /**
     * Нормализация имени перед сравнением.
     *
     * Например:
     *
     * "  Ivan   Petrov "
     *
     * превращается в:
     *
     * "ivan petrov"
     */
    private String normalizeName(String value) {

        return value
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    /**
     * Нормализованная Levenshtein similarity.
     *
     * Возвращает процент:
     *
     * 100.0 = полное совпадение
     * 0.0   = полное несовпадение
     */
    private double calculateSimilarity(
            String first,
            String second
    ) {

        if (first.equals(second)) {
            return 100.0;
        }

        if (first.isEmpty() || second.isEmpty()) {
            return 0.0;
        }

        int distance = levenshteinDistance(
                first,
                second
        );

        int maxLength = Math.max(
                first.length(),
                second.length()
        );

        return (
                1.0 -
                        ((double) distance / maxLength)
        ) * 100.0;
    }

    /**
     * Классический алгоритм Levenshtein Distance.
     *
     * Считает минимальное количество:
     *
     * - вставок;
     * - удалений;
     * - замен;
     *
     * необходимых для превращения одной строки
     * в другую.
     */
    private int levenshteinDistance(
            String first,
            String second
    ) {

        int[] previous =
                new int[second.length() + 1];

        int[] current =
                new int[second.length() + 1];

        for (int j = 0; j <= second.length(); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= first.length(); i++) {

            current[0] = i;

            for (int j = 1; j <= second.length(); j++) {

                int insertion =
                        current[j - 1] + 1;

                int deletion =
                        previous[j] + 1;

                int substitution =
                        previous[j - 1]
                                + (
                                first.charAt(i - 1)
                                        == second.charAt(j - 1)
                                        ? 0
                                        : 1
                        );

                current[j] = Math.min(
                        Math.min(
                                insertion,
                                deletion
                        ),
                        substitution
                );
            }

            int[] temp = previous;
            previous = current;
            current = temp;
        }

        return previous[second.length()];
    }

    /**
     * Округление similarity до двух знаков.
     *
     * Например:
     * 92.857142...
     *
     * станет:
     * 92.86
     */
    private double roundScore(double score) {

        return Math.round(score * 100.0) / 100.0;
    }
}