package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.service.film.FilmServiceInterface;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/films")
@Slf4j
public class FilmController {
    private final FilmServiceInterface filmService;

    public FilmController(FilmServiceInterface filmService) {
        this.filmService = filmService;
    }

    @PostMapping
    public Film add(@Valid @RequestBody Film film) throws ValidationException {
        return filmService.add(film);
    }

    @PutMapping
    public Film update(@Valid @RequestBody Film newFilm) throws ValidationException {
        return filmService.update(newFilm);
    }

    @PutMapping("/{filmId}/like/{userId}")
    public ResponseEntity<Void> likeFilm(@PathVariable Long filmId, @PathVariable Long userId) throws ValidationException {
        filmService.likeFilm(filmId, userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{filmId}/like/{userId}")
    public ResponseEntity<Void> unlikeFilm(@PathVariable Long filmId, @PathVariable Long userId) throws ValidationException {
        filmService.unlikeFilm(filmId, userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/popular")
    public List<Film> getPopular(@RequestParam(defaultValue = "10") int count) {
        return filmService.getPopular(count);
    }

    @GetMapping
    public Collection<Film> getAll() {
        return filmService.getAll();
    }
}
