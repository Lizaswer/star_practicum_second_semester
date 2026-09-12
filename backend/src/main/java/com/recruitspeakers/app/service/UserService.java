package com.recruitspeakers.app.service;

import com.recruitspeakers.app.api.CreateUserRequest;
import com.recruitspeakers.app.domain.Speaker;
import com.recruitspeakers.app.domain.User;
import com.recruitspeakers.app.repository.SpeakerRepository;
import com.recruitspeakers.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@Service
public class UserService {

    private static final String ROLE_SPEAKER = "SPEAKER";

    private final UserRepository userRepository;
    private final SpeakerRepository speakerRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            SpeakerRepository speakerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.speakerRepository = speakerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Создание пользователя.
     *
     * User хранит только данные аккаунта.
     *
     * Если пользователь является SPEAKER,
     * дополнительно создаётся профиль Speaker.
     */
    @org.springframework.transaction.annotation.Transactional
    public User createUser(CreateUserRequest req) {

        if (req.name() == null || req.name().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (req.email() == null || req.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Обычная регистрация создаёт только SPEAKER.
        String role = ROLE_SPEAKER;

        // Проверяем, что email ещё не занят.
        if (userRepository.findByEmailIgnoreCase(req.email().trim()).isPresent()) {
            throw new IllegalArgumentException(
                    "User with this email already exists"
            );
        }

        // ========================================================
        // СОЗДАЁМ USER
        // ========================================================

        User user = new User();

        user.setName(req.name());
        user.setEmail(req.email().trim().toLowerCase(java.util.Locale.ROOT));
        user.setRole(role);
        user.setBio(req.bio());

        // Пароль сохраняем только как BCrypt-хеш.
        user.setPasswordHash(
                passwordEncoder.encode(req.password())
        );

        User savedUser = userRepository.save(user);

        // ========================================================
        // СОЗДАЁМ SPEAKER
        // ========================================================

        Speaker speaker = new Speaker();

        speaker.setUserId(savedUser.getId());
        speaker.setCity(req.city());
        speaker.setPosition(req.position());
        speaker.setExternalTalksCount(0);
        speaker.setNps(null);
        speaker.setPotential(null);

        speaker.setPromotionCandidate(
                false
        );

        speaker.setIsVerified(false);
        speaker.setCreatedAt(java.time.LocalDateTime.now());
        speakerRepository.save(speaker);

        return savedUser;
    }

    /**
     * Получить пользователя по ID.
     */
    public User getUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "User not found: " + id
                        )
                );
    }

    /**
     * Получить всех пользователей.
     */
    public List<User> getAll() {

        return StreamSupport
                .stream(
                        userRepository
                                .findAll()
                                .spliterator(),
                        false
                )
                .toList();
    }
}