package com.recruitspeakers.app.repository;

import com.recruitspeakers.app.domain.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    // Поиск всех пользователей с определённой ролью
    List<User> findByRole(String role);

    // Пользователи с ролью и NPS >= порога
    List<User> findByRoleAndNpsGreaterThanEqual(String role, Double nps);

    // Поиск пользователя по email без учёта регистра
    Optional<User> findByEmailIgnoreCase(String email);
}