package ru.yandex.practicum.filmorate.service.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class UserService implements UserServiceInterface {
    private final UserStorage userStorage;

    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public User addNewFriend(Long userId, Long friendId) {
        usersIsExist(friendId, userId);
        User user = userStorage.findUserById(userId);
        User friend = userStorage.findUserById(friendId);
        user.addFriend(friendId);
        friend.addFriend(userId);
        userStorage.update(user);
        userStorage.update(friend);
        return user;
    }

    @Override
    public User deleteFromFriends(Long userId1, Long userId2) {
        usersIsExist(userId2, userId1);
        User user1 = userStorage.findUserById(userId1);
        User user2 = userStorage.findUserById(userId2);
        user1.deleteFriend(userId2);
        user2.deleteFriend(userId1);
        userStorage.update(user1);
        userStorage.update(user2);
        return user1;
    }

    @Override
    public List<User> getCommon(Long userId, Long userForCompareId) {
        usersIsExist(userForCompareId, userId);
        Set<Long> usersFriends = new HashSet<>(userStorage.findUserById(userId).getFriends());
        Set<Long> usersForCompareFriends = new HashSet<>(userStorage.findUserById(userForCompareId).getFriends());
        usersFriends.retainAll(usersForCompareFriends);
        return usersFriends.stream()
                .map(userStorage::findUserById)
                .toList();
    }

    @Override
    public User add(User user) {
        return userStorage.add(user);
    }

    @Override
    public User update(User newUser) {
        return userStorage.update(newUser);
    }

    @Override
    public Collection<User> getAll() {
        return userStorage.getAll();
    }

    @Override
    public List<User> getFriends(long id) {
        User user =  userStorage.findUserById(id);
        if (user == null) {
            throw new NotFoundException("Пользователь с id" + id + "не найден");
        }
        return user.getFriends().stream()
                .map(userStorage::findUserById)
                .toList();
    }

    private void usersIsExist(Long friendId, Long userId) {
        User friend = userStorage.findUserById(friendId);
        User user = userStorage.findUserById(userId);
        if (friend == null || user == null) {
            throw new NotFoundException("Один из пользователей не найден");
        }
    }
}
