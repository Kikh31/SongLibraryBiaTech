package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.ArtistResponse;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.service.AlbumService;
import org.parnassolutions.songlibrarybiatech.service.ArtistService;
import org.parnassolutions.songlibrarybiatech.service.SongService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {
    private static final Long ARTIST_ID = 1L;
    private static final Long NON_EXISTING_ID = 9999L;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private SongService songService;

    @Mock
    private AlbumService albumService;

    @InjectMocks
    private ArtistService artistService;

    @Test
    void createArtist_returnsArtistResponse() {
        ArtistRequest artistRequest = new ArtistRequest("nickname");

        when(artistRepository.save(any(Artist.class))).thenAnswer(args ->
        {
            Artist artist = args.getArgument(0);
            artist.setId(ARTIST_ID);
            return artist;
        });

        ArtistResponse response = artistService.createArtist(artistRequest);

        verify(artistRepository).save(any(Artist.class));
        assertEquals(ARTIST_ID, response.id());
        assertEquals("nickname", response.nickname());
    }

    @Test
    void getArtistById_withExistingId_returnsArtistResponse() {
        Artist artist = new Artist(ARTIST_ID, "nickname", List.of(), List.of());

        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(artist));

        ArtistResponse response = artistService.getArtistById(ARTIST_ID);

        assertEquals(ARTIST_ID, response.id());
        assertEquals("nickname", response.nickname());
    }

    @Test
    void getArtistById_withNonExistingId_throwsEntityNotFoundException() {
        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> artistService.getArtistById(NON_EXISTING_ID));
    }

    @Test
    void getAllArtists_withExistingArtists_returnsArtistResponses() {
        Artist artist1 = new Artist(1L, "nickname1", List.of(), List.of());
        Artist artist2 = new Artist(2L, "nickname2", List.of(), List.of());

        when(artistRepository.findAll()).thenReturn(List.of(artist1, artist2));

        List<ArtistResponse> responses = artistService.getAllArtists();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllArtists_withNonExistingArtists_returnsEmptyList() {
        when(artistRepository.findAll()).thenReturn(List.of());

        List<ArtistResponse> responses = artistService.getAllArtists();

        assertEquals(0, responses.size());
    }

    @Test
    void updateArtist_withValidRequest_returnsUpdatedArtistResponse() {
        Artist oldArtist = new Artist(ARTIST_ID, "oldNickname", List.of(), List.of());
        ArtistUpdateRequest artistRequest = new ArtistUpdateRequest("newNickname");

        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(oldArtist));
        when(artistRepository.save(any(Artist.class))).thenAnswer(args -> args.getArgument(0));

        ArtistResponse response = artistService.updateArtist(ARTIST_ID, artistRequest);

        verify(artistRepository).save(any(Artist.class));
        assertEquals(ARTIST_ID, response.id());
        assertEquals("newNickname", response.nickname());
    }

    @Test
    void updateArtist_withNonExistingId_throwsEntityNotFoundException() {
        ArtistUpdateRequest artistRequest = new ArtistUpdateRequest("newNickname");

        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> artistService.updateArtist(NON_EXISTING_ID, artistRequest));
    }

    @Test
    void deleteArtist_withExistingId_deletesSuccessfully() {
        when(artistRepository.existsById(ARTIST_ID)).thenReturn(true);

        artistService.deleteArtist(ARTIST_ID);

        verify(artistRepository).deleteById(ARTIST_ID);
    }

    @Test
    void deleteArtist_withNonExistingId_throwsEntityNotFoundException() {
        when(artistRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> artistService.deleteArtist(NON_EXISTING_ID));
    }
}
