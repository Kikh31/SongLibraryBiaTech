package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.GenreUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.GenreResponse;
import org.parnassolutions.songlibrarybiatech.entity.Genre;
import org.parnassolutions.songlibrarybiatech.repository.GenreRepository;
import org.parnassolutions.songlibrarybiatech.service.GenreService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenreServiceTest {
    private final static Long GENRE_ID = 1L;
    private final static Long NON_EXISTING_ID = 9999L;

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GenreService genreService;

    @Test
    void createGenre_returnsGenreResponse() {
        GenreRequest genreRequest = new GenreRequest("genreName");

        when(genreRepository.save(any(Genre.class))).thenAnswer(args ->
        {
            Genre genre = args.getArgument(0);
            genre.setId(GENRE_ID);
            return genre;
        });

        GenreResponse response = genreService.createGenre(genreRequest);

        verify(genreRepository).save(any(Genre.class));
        assertEquals(GENRE_ID, response.id());
        assertEquals("genreName", response.name());
    }

    @Test
    void getGenreById_withExistingId_returnsGenreResponse() {
        Genre genre = new Genre(GENRE_ID, "genreName", List.of());

        when(genreRepository.findById(GENRE_ID)).thenReturn(Optional.of(genre));

        GenreResponse response = genreService.getGenreById(GENRE_ID);

        assertEquals(GENRE_ID, response.id());
        assertEquals("genreName", response.name());
    }

    @Test
    void getGenreById_withNonExistingId_returnsGenreResponse() {
        when(genreRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> genreService.getGenreById(NON_EXISTING_ID));
    }

    @Test
    void getAllGenres_withExistingGenres_returnsGenreResponses() {
        Genre genre1 = new Genre(1L, "genreName1", List.of());
        Genre genre2 = new Genre(2L, "genreName2", List.of());

        when(genreRepository.findAll()).thenReturn(List.of(genre1, genre2));

        List<GenreResponse> responses = genreService.getAllGenres();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllGenres_withNonExistingGenres_returnsEmptyList() {
        when(genreRepository.findAll()).thenReturn(List.of());

        List<GenreResponse> responses = genreService.getAllGenres();

        assertEquals(0, responses.size());
    }

    @Test
    void updateGenre_withValidRequest_returnsUpdatedGenreResponse() {
        Genre oldGenre = new Genre(GENRE_ID, "oldGenreName", List.of());
        GenreUpdateRequest genreRequest = new GenreUpdateRequest("newGenreName");

        when(genreRepository.findById(GENRE_ID)).thenReturn(Optional.of(oldGenre));
        when(genreRepository.save(any(Genre.class))).thenAnswer(args -> args.getArgument(0));

        GenreResponse response = genreService.updateGenre(GENRE_ID, genreRequest);

        verify(genreRepository).save(any(Genre.class));
        assertEquals(GENRE_ID, response.id());
        assertEquals("newGenreName", response.name());
    }

    @Test
    void updateGenre_withNonExistingId_throwsEntityNotFoundException() {
        GenreUpdateRequest genreRequest = new GenreUpdateRequest("newGenreName");

        when(genreRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> genreService.updateGenre(NON_EXISTING_ID, genreRequest));
    }

    @Test
    void deleteGenre_withExistingId_deletesSuccessfully() {
        when(genreRepository.existsById(GENRE_ID)).thenReturn(true);

        genreService.deleteGenre(GENRE_ID);

        verify(genreRepository).deleteById(GENRE_ID);
    }

    @Test
    void deleteGenre_withNonExistingId_throwsEntityNotFoundException() {
        when(genreRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> genreService.deleteGenre(NON_EXISTING_ID));
    }
}
