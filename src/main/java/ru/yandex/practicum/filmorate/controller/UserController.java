package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final Map<Long, User> users = new HashMap<>();

    @PostMapping
    public User add(@Valid @RequestBody User user) throws ValidationException {
        String errorMessage;
        if (user.getName().isBlank())
            user.setName(user.getLogin());
        if (user.getBirthday().isAfter(LocalDate.now())) {
            errorMessage = "Дата рождения пользователя не может быть в будущем";
            log.error("Ошибка валидации: {}", errorMessage);
            throw new ValidationException(errorMessage);
        }
        if (users.values().stream().anyMatch(u -> u.getEmail().equals(user.getEmail()))) {
            errorMessage = "Этот имейл уже используется";
            log.error("Ошибка валидации: {}", errorMessage);
            throw new ValidationException(errorMessage);
        }
        user.setId(getNextId());
        users.put(user.getId(), user);
        log.info("Добавили пользователя: {}", user.getName());
        return user;
    }

    private long getNextId() {
        long currentMaxId = users.values()
                .stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }

    @PutMapping
    public User update(@Valid @RequestBody User newUser) throws ValidationException {
        String errorMessage;
        if (users.values().stream().anyMatch(u -> u.getEmail().equals(newUser.getEmail()) &&
                u.getId() != newUser.getId())) {
            log.info("Обновляем данные пользователя: {}", newUser.getName());
            if (newUser.getName().isBlank()) {
                newUser.setName(newUser.getLogin());
            }
            users.put(newUser.getId(), newUser);
            return newUser;
        }
        errorMessage = "Пользователь с id = " + newUser.getId() + " не найден";
        log.error(errorMessage);
        throw new ValidationException(errorMessage);
    }

    @GetMapping
    public Collection<User> getAll() {
        return users.values();
    }
}
