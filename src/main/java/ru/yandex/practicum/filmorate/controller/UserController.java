package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.user.UserServiceInterface;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    private final UserServiceInterface userService;

    public UserController(UserServiceInterface userService) {
        this.userService = userService;
    }

    @PostMapping
    public User add(@Valid @RequestBody User user) throws ValidationException {
        return userService.add(user);
    }

    @PutMapping("/{userId1}/friends/{userId2}")
    public ResponseEntity<User> addNewFriend(@PathVariable long userId1,
                                             @PathVariable long userId2) {
        User user = userService.addNewFriend(userId1, userId2);
        return ResponseEntity.ok(user);
    }

    @PutMapping
    public User update(@Valid @RequestBody User newUser) throws ValidationException {
        return userService.update(newUser);
    }

    @DeleteMapping("/{userId1}/friends/{userId2}")
    public ResponseEntity<User> deleteFromFriends(@PathVariable long userId1,
                                                  @PathVariable long userId2) {
        User user = userService.deleteFromFriends(userId1, userId2);
        return ResponseEntity.ok(user);
    }


    @GetMapping("/{userId1}/friends/common/{userId2}")
    public ResponseEntity<List<User>> getCommonFriends(
            @PathVariable long userId1,
            @PathVariable long userId2) {

        return ResponseEntity.ok(userService.getCommon(userId1, userId2));
    }

    @GetMapping("/{userId}/friends")
    public ResponseEntity<List<User>> getFriends(
            @PathVariable long userId) {
        return ResponseEntity.ok(userService.getFriends(userId));
    }

    @GetMapping
    public Collection<User> getAll() {
        return userService.getAll();
    }
}
