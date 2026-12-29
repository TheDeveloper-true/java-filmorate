package ru.yandex.practicum.filmorate.service.film;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.film.FilmStorage;
import ru.yandex.practicum.filmorate.storage.user.UserStorage;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Service
public class FilmService implements FilmServiceInterface {
    private final FilmStorage filmStorage;
    private final UserStorage userStorage;

    public FilmService(FilmStorage filmStorage, UserStorage userStorage) {
        this.filmStorage = filmStorage;
        this.userStorage = userStorage;
    }

    @Override
    public void likeFilm(long filmId, long userId) {
        Film film = filmStorage.findFilmById(filmId);
        if (film == null) {
            throw new NotFoundException("Фильм не найден");
        }
        if (userStorage.findUserById(userId) == null) {
            throw new NotFoundException("Пользователь не найден");
        }
        if (film.getLikes().contains(userId)) {
            throw new ValidationException("Этот пользователь уже поставил лайк");
        }
        film.getLikes().add(userId);
        filmStorage.update(film);
    }

    @Override
    public void unlikeFilm(long filmId, long userId) {
        Film film = filmStorage.findFilmById(filmId);
        if (film == null) {
            throw new NotFoundException("Фильм не найден");
        }
        if (!film.getLikes().remove(userId)) {
            throw new NotFoundException("Этот пользователь ещё не поставил лайк");
        }
        filmStorage.update(film);
    }

    @Override
    public List<Film> getPopular(int count) {
        if (count <= 0) {
            count = 10;
        }
        return filmStorage.getAll().stream()
                .sorted(Comparator.comparingInt((Film f) -> f.getLikes().size()).reversed())
                .limit(count)
                .toList();
    }

    @Override
    public Film add(Film film) throws ValidationException {
        return filmStorage.add(film);
    }

    @Override
    public Film update(Film newFilm) throws ValidationException {
        return filmStorage.update(newFilm);
    }

    @Override
    public Collection<Film> getAll() {
        return filmStorage.getAll();
    }
}
