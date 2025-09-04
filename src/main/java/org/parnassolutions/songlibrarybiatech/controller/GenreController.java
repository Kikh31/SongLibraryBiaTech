package org.parnassolutions.songlibrarybiatech.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.GenreResponse;
import org.parnassolutions.songlibrarybiatech.service.GenreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenreController {
    private final GenreService genreService;

    @PostMapping
    public ResponseEntity<GenreResponse> createGenre(@RequestBody @Valid GenreRequest request) {
        GenreResponse genreResponse = genreService.createGenre(request);
        return ResponseEntity.created(URI.create("/api/genres/" + genreResponse.id()))
                .body(genreResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenreResponse> getGenreById(@PathVariable Long id) {
        GenreResponse genreResponse = genreService.getGenreById(id);
        return ResponseEntity.ok(genreResponse);
    }

    @GetMapping
    public ResponseEntity<List<GenreResponse>> getAllGenres() {
        List<GenreResponse> genreResponses = genreService.getAllGenres();
        return ResponseEntity.ok(genreResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<GenreResponse> updateGenre(@PathVariable Long id, @RequestBody @Valid GenreUpdateRequest request) {
        GenreResponse genreResponse = genreService.updateGenre(id, request);
        return ResponseEntity.ok(genreResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenre(@PathVariable Long id) {
        genreService.deleteGenre(id);
        return ResponseEntity.noContent().build();
    }
}
