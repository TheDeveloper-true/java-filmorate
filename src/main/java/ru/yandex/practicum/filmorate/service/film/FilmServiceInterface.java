package ru.yandex.practicum.filmorate.service.film;

import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;
import java.util.List;

public interface FilmServiceInterface {
    void likeFilm(long filmId, long userId);

    void unlikeFilm(long filmId, long userId);

    List<Film> getPopular(int count);

    Film add(Film film) throws ValidationException;

    Film update(Film newFilm) throws ValidationException;

    Collection<Film> getAll();
}
