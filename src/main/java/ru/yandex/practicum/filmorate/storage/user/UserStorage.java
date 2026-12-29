package ru.yandex.practicum.filmorate.storage.user;

import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;

public interface UserStorage {

    User add(User user) throws ValidationException;

    User update(User newUser) throws ValidationException;

    User findUserById(long id);

    Collection<User> getAll();
}
