package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {

    private final Map<Long, Film> films = new HashMap<>();

    @PostMapping
    public Film add(@Valid @RequestBody Film film) throws ValidationException {
        String errorMessage;
        LocalDate minDate = LocalDate.of(1895, 12, 28);
        if (film.getReleaseDate().isBefore(minDate)) {
            errorMessage = "Первый фильм вышел 28 декабря 1895 года, до этой даты фильмов не было";
            log.error(errorMessage);
            throw new ValidationException(errorMessage);
        }
        film.setId(getNextId());
        log.info("Добавляем фильм: {}", film.getName());
        films.put(film.getId(), film);
        return film;
    }

    private long getNextId() {
        long currentMaxId = films.values()
                .stream()
                .mapToLong(Film::getId)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }


    @PutMapping
    public Film update(@Valid @RequestBody Film newFilm) throws ValidationException {
        if (films.get(newFilm.getId()) == null) {
            throw new NotFoundException("Фильм " + newFilm.getName() + " не найден");
        }
        films.put(newFilm.getId(), newFilm);
        log.info("Обновляем фильм: {}", newFilm.getName());
        return newFilm;
    }

    @GetMapping
    public Collection<Film> getAll() {
        return films.values();
    }

}
