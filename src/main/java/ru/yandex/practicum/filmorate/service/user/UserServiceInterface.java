package ru.yandex.practicum.filmorate.service.user;

import ru.yandex.practicum.filmorate.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface UserServiceInterface {
    User addNewFriend(Long userId, Long friendId);

    User deleteFromFriends(Long userId, Long friendId);

    List<User> getCommon(Long user, Long userForCompare);

    User add(User user);

    User update(User newUser);

    List<User> getFriends(long id);
    Collection<User> getAll();
}
