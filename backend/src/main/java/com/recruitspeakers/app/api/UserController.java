package com.recruitspeakers.app.api;

import com.recruitspeakers.app.domain.User;
import com.recruitspeakers.app.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/users")
    public ResponseEntity<User> create(@RequestBody CreateUserRequest request) {
        User created = service.createUser(request);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/users/{id}")
    public User get(@PathVariable Long id) {
        return service.getUser(id);
    }

    @GetMapping("/users")
    public List<User> list() {
        return service.getAll();
    }
}