package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.AlbumResponse;
import org.parnassolutions.songlibrarybiatech.dto.response.SongResponse;
import org.parnassolutions.songlibrarybiatech.entity.Album;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.repository.AlbumRepository;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.parnassolutions.songlibrarybiatech.service.AlbumService;
import org.parnassolutions.songlibrarybiatech.service.FileService;
import org.parnassolutions.songlibrarybiatech.service.SongService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {
    private static final Long ALBUM_ID = 1L;
    private static final Long ALBUM_ID_NEXT = 2L;
    private static final Long ARTIST_ID = 10L;
    private static final Long ARTIST_ID_NEXT = 11L;
    private static final Long SONG_ID = 100L;
    private static final Long NON_EXISTING_ID = 9999L;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private SongRepository songRepository;

    @Mock
    private SongService songService;

    @Mock
    private FileService fileService;

    @InjectMocks
    private AlbumService albumService;

    @Test
    void createAlbum_withValidRequest_returnsAlbumResponse() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);

        AlbumRequest albumRequest = new AlbumRequest("albumTitle", ARTIST_ID, 2000, "coverFileName");

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("coverUrl");
        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(artist));
        when(albumRepository.save(any(Album.class))).thenAnswer(args ->
        {
            Album album = args.getArgument(0);
            album.setId(ALBUM_ID);
            return album;
        });

        AlbumResponse response = albumService.createAlbum(albumRequest);

        verify(albumRepository).save(any(Album.class));
        assertEquals(ALBUM_ID, response.id());
        assertEquals("albumTitle", response.title());
        assertEquals("artistNickname", response.artistNickname());
        assertEquals(2000, response.releaseYear());
        assertEquals("coverUrl", response.coverUrl());
    }

    @Test
    void createAlbum_withNonExistingArtist_throwsEntityNotFoundException() {
        AlbumRequest albumRequest = new AlbumRequest(null, NON_EXISTING_ID, null, null);

        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.createAlbum(albumRequest));
    }

    @Test
    void getAlbumById_withExistingId_returnsAlbumResponse() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album album = new Album(ALBUM_ID, "albumTitle", artist, 2000, "coverUrl", List.of());

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("coverUrl");
        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));

        AlbumResponse response = albumService.getAlbumById(album.getId());

        assertEquals(ALBUM_ID, response.id());
        assertEquals("albumTitle", response.title());
        assertEquals("artistNickname", response.artistNickname());
        assertEquals(2000, response.releaseYear());
        assertEquals("coverUrl", response.coverUrl());
    }

    @Test
    void getAlbumById_withNonExistingId_throwsEntityNotFoundException() {
        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.getAlbumById(NON_EXISTING_ID));
    }

    @Test
    void getAllAlbums_withExistingSongs_returnsAlbumResponses() {
        Artist artist1 = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album album1 = new Album(ALBUM_ID, "albumTitle", artist1, 2000, "coverFileName", List.of());

        Artist artist2 = new Artist(ARTIST_ID_NEXT, "artistNickname", null, null);
        Album album2 = new Album(ALBUM_ID_NEXT, "albumTitle", artist2, 2000, "coverFileName", List.of());

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("coverUrl");
        when(albumRepository.findAll()).thenReturn(List.of(album1, album2));

        List<AlbumResponse> responses = albumService.getAllAlbums();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllAlbums_withNonExistingSongs_returnsEmptyList() {
        when(albumRepository.findAll()).thenReturn(List.of());

        List<AlbumResponse> responses = albumService.getAllAlbums();

        assertEquals(0, responses.size());
    }

    @Test
    void updateAlbum_withValidRequest_returnsUpdatedAlbumResponse() {
        Artist oldArtist = new Artist(ARTIST_ID, "oldArtistNickname", null, null);
        Album oldAlbum = new Album(ALBUM_ID, "oldAlbumTitle", oldArtist, 2000, "oldCoverUrl", List.of());

        Artist newArtist = new Artist(ARTIST_ID_NEXT, "newArtistNickname", null, null);
        AlbumUpdateRequest albumRequest = new AlbumUpdateRequest("newTitle", ARTIST_ID_NEXT, 2001, "newCoverFileName");

        when(fileService.getImagePresignedUrl("newCoverFileName")).thenReturn("newCoverUrl");
        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(oldAlbum));
        when(artistRepository.findById(ARTIST_ID_NEXT)).thenReturn(Optional.of(newArtist));
        when(albumRepository.save(any(Album.class))).thenAnswer(args -> args.getArgument(0));

        AlbumResponse response = albumService.updateAlbum(ALBUM_ID, albumRequest);

        verify(albumRepository).save(any(Album.class));
        assertEquals(ALBUM_ID, response.id());
        assertEquals("newTitle", response.title());
        assertEquals("newArtistNickname", response.artistNickname());
        assertEquals(2001, response.releaseYear());
        assertEquals("newCoverUrl", response.coverUrl());
    }

    @Test
    void updateAlbum_withNonExistingId_throwsEntityNotFoundException() {
        AlbumUpdateRequest albumRequest = new AlbumUpdateRequest("newTitle", null, null, null);

        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.updateAlbum(NON_EXISTING_ID, albumRequest));
    }

    @Test
    void updateAlbum_withNonExistingArtistId_throwsEntityNotFoundException() {
        Artist oldArtist = new Artist(ARTIST_ID, "oldArtistNickname", null, null);
        Album oldAlbum = new Album(ALBUM_ID, "oldAlbumTitle", oldArtist, null, null, List.of());

        AlbumUpdateRequest albumRequest = new AlbumUpdateRequest(null, NON_EXISTING_ID, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(oldAlbum));
        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.updateAlbum(ALBUM_ID, albumRequest));
    }

    @Test
    void deleteAlbum_withExistingId_deletesSuccessfully() {
        when(albumRepository.existsById(ALBUM_ID)).thenReturn(true);

        albumService.deleteAlbum(ALBUM_ID);

        verify(albumRepository).deleteById(ALBUM_ID);
    }

    @Test
    void deleteAlbum_withNonExistingId_throwsEntityNotFoundException() {
        when(albumRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> albumService.deleteAlbum(NON_EXISTING_ID));
    }

    @Test
    void addSongToAlbum_withExistingIds_returnsAlbumResponseWithSong() {
        Artist artist = new Artist(ARTIST_ID, null, null, null);
        Album album = new Album(ALBUM_ID, null, artist, null, null, new ArrayList<>());
        Song song = new Song(SONG_ID, null, artist, null, null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));
        when(songRepository.save(any(Song.class))).thenAnswer(args -> args.getArgument(0));

        when(songService.mapSongEntityToResponse(any(Song.class))).thenAnswer(args ->
        {
            Song s = args.getArgument(0);
            return new SongResponse(
                    s.getId(),
                    null,
                    null,
                    s.getAlbum() != null ? s.getAlbum().getId() : null,
                    null,
                    null,
                    null
            );
        });

        AlbumResponse response = albumService.addSongToAlbum(ALBUM_ID, SONG_ID);

        verify(songRepository).save(any(Song.class));
        assertEquals(SONG_ID, response.songs().getFirst().id());
        assertEquals(ALBUM_ID, response.songs().getFirst().albumId());
    }

    @Test
    void addSongToAlbum_withNonExistingAlbumId_throwsEntityNotFoundException() {
        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.addSongToAlbum(NON_EXISTING_ID, SONG_ID));
    }

    @Test
    void addSongToAlbum_withNonExistingSongId_throwsEntityNotFoundException() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.addSongToAlbum(ALBUM_ID, NON_EXISTING_ID));
    }

    @Test
    void addSongToAlbum_whenSongAlreadyInAlbum_throwsEntityExistsException() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);
        Song song = new Song(SONG_ID, "songTitle", null, album, null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        assertThrows(EntityExistsException.class, () -> albumService.addSongToAlbum(ALBUM_ID, SONG_ID));
    }

    @Test
    void removeSongFromAlbum_withExistingIds_removesSuccessfully() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);
        Song song = new Song(SONG_ID, "songTitle", null, album, null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));
        when(songRepository.save(any(Song.class))).thenAnswer(args -> args.getArgument(0));

        albumService.removeSongFromAlbum(ALBUM_ID, SONG_ID);

        assertNull(song.getAlbum());
        verify(songRepository).save(any(Song.class));
    }

    @Test
    void removeSongFromAlbum_withNonExistingAlbumId_throwsEntityNotFoundException() {
        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.removeSongFromAlbum(NON_EXISTING_ID, SONG_ID));
    }

    @Test
    void removeSongFromAlbum_withNonExistingSongId_throwsEntityNotFoundException() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> albumService.removeSongFromAlbum(ALBUM_ID, NON_EXISTING_ID));
    }

    @Test
    void removeSongFromAlbum_whenSongAlbumIsNull_doesNothing() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);
        Song song = new Song(SONG_ID, "songTitle", null, null, null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        albumService.removeSongFromAlbum(ALBUM_ID, SONG_ID);

        assertNull(song.getAlbum());
        verify(songRepository, never()).save(any());
    }

    @Test
    void removeSongFromAlbum_whenSongInAnotherAlbum_doesNothing() {
        Album album = new Album(ALBUM_ID, "albumTitle", null, null, null, null);
        Album anotherAlbum = new Album(ALBUM_ID_NEXT, "anotherAlbumTitle", null, null, null, null);
        Song song = new Song(SONG_ID, "songTitle", null, anotherAlbum, null, null, null, null);

        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        albumService.removeSongFromAlbum(ALBUM_ID, SONG_ID);

        assertSame(anotherAlbum, song.getAlbum());
        verify(songRepository, never()).save(any());
    }
}
