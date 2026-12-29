package ru.yandex.practicum.filmorate.storage.film;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class InMemoryFilmStorage implements FilmStorage {
    private final Map<Long, Film> films = new HashMap<>();
    private static final String ERROR_MESSAGE = "Первый фильм вышел 28 декабря 1895 года, до этой даты фильмов не было";

    public Film add(Film film) throws ValidationException {
        LocalDate minDate = LocalDate.of(1895, 12, 28);
        if (film.getReleaseDate().isBefore(minDate)) {
            log.error(ERROR_MESSAGE);
            throw new ValidationException(ERROR_MESSAGE);
        }
        film.setId(getNextId());
        log.info("Добавляем фильм: {}", film.getName());
        films.put(film.getId(), film);
        return film;
    }

    public Film update(Film newFilm) throws ValidationException {
        if (films.get(newFilm.getId()) == null) {
            throw new NotFoundException("Фильм " + newFilm.getName() + " не найден");
        }
        films.put(newFilm.getId(), newFilm);
        log.info("Обновляем фильм: {}", newFilm.getName());
        return newFilm;
    }

    public Collection<Film> getAll() {
        return films.values();
    }

    public Film findFilmById(Long filmId) {
        return films.get(filmId);
    }

    private long getNextId() {
        long currentMaxId = films.values()
                .stream()
                .mapToLong(Film::getId)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }

}
