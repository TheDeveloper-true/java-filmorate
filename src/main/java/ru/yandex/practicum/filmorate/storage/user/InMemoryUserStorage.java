package ru.yandex.practicum.filmorate.storage.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Long, User> users = new HashMap<>();

    public User add(User user) throws ValidationException {
        String errorMessage;
        if (user.getName() == null || user.getName().isBlank())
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

    public User update(User newUser) throws ValidationException {
        if (users.get(newUser.getId()) == null) {
            log.error("Пользователь с id = {} не найден", newUser.getId());
            throw new NotFoundException("Пользователь с id = " + newUser.getId() + " не найден");
        }
        if (users.values().stream().anyMatch(u -> u.getEmail().equals(newUser.getEmail()) &&
                u.getId() != newUser.getId())) {
            String errorMessage = "этот имейл уже используется";
            log.error("Ошибка валидации: {}", errorMessage);
            throw new ValidationException(errorMessage);
        }
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            newUser.setName(newUser.getLogin());
        }
        log.info("Обновляем данные пользователя: {}", newUser.getName());
        users.put(newUser.getId(), newUser);
        return newUser;
    }

    public Collection<User> getAll() {
        return users.values();
    }

    public User findUserById(long id) {
        return users.get(id);
    }

    private long getNextId() {
        long currentMaxId = users.values()
                .stream()
                .mapToLong(User::getId)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }
}
