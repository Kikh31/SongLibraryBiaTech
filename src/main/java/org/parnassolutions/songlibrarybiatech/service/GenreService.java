package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.GenreResponse;
import org.parnassolutions.songlibrarybiatech.entity.Genre;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.repository.GenreRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {
    private final GenreRepository genreRepository;

    @Transactional
    public GenreResponse createGenre(GenreRequest request) {
        Genre genre = genreRepository.save(mapGenreRequestToEntity(request));
        return mapGenreEntityToResponse(genre);
    }

    @Transactional(readOnly = true)
    public GenreResponse getGenreById(Long id) {
        Genre genre = genreRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Genre with id " + id + " not found"));

        return mapGenreEntityToResponse(genre);
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {
        return genreRepository.findAll().stream()
                .map(this::mapGenreEntityToResponse)
                .toList();
    }

    @Transactional
    public GenreResponse updateGenre(Long id, GenreUpdateRequest request) {
        Genre genre = genreRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Genre with id " + id + " not found"));

        if (request.name() != null) {
            genre.setName(request.name());
        }

        Genre genreUpd = genreRepository.save(genre);
        return mapGenreEntityToResponse(genreUpd);
    }

    @Transactional
    public void deleteGenre(Long id) {
        if (!genreRepository.existsById(id)) {
            throw new EntityNotFoundException("Genre with id " + id + " not found");
        }

        genreRepository.deleteById(id);
    }

    private Genre mapGenreRequestToEntity(GenreRequest request) {
        Genre genre = new Genre();
        genre.setName(request.name());

        return genre;
    }

    public GenreResponse mapGenreEntityToResponse(Genre genre) {
        return new GenreResponse(
                genre.getId(),
                genre.getName()
        );
    }
}
