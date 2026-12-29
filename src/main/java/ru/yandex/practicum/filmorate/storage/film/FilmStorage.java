package ru.yandex.practicum.filmorate.storage.film;

import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.Collection;

public interface FilmStorage {

    Film add(Film film) throws ValidationException;

    Film update(Film newFilm) throws ValidationException;

    Collection<Film> getAll();

    Film findFilmById(Long FilmId);
}
