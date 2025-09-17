package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.SongRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.SongUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.SongResponse;
import org.parnassolutions.songlibrarybiatech.entity.Album;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.entity.Genre;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.repository.AlbumRepository;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.repository.GenreRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.parnassolutions.songlibrarybiatech.service.FileService;
import org.parnassolutions.songlibrarybiatech.service.SongService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {
    private final static Long SONG_ID = 1L;
    private final static Long SONG_ID_NEXT = 2L;
    private final static Long ARTIST_ID = 10L;
    private final static Long ARTIST_ID_NEXT = 11L;
    private final static Long ALBUM_ID = 100L;
    private final static Long ALBUM_ID_NEXT = 101L;
    private final static Long GENRE_ID = 1000L;
    private final static Long GENRE_ID_NEXT = 1001L;
    private static final Long NON_EXISTING_ID = 9999L;

    @Mock
    private SongRepository songRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private FileService fileService;

    @InjectMocks
    private SongService songService;

    @Test
    void createSong_withValidRequest_returnsSongResponse() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album album = new Album(ALBUM_ID, "albumTitle", artist, 2000, "coverUrl", null);
        Genre genre = new Genre(GENRE_ID, "Rock", null);

        SongRequest songRequest = new SongRequest("title", ARTIST_ID, ALBUM_ID, "fileName", "coverFileName", List.of(GENRE_ID));

        when(fileService.getSongPresignedUrl("fileName")).thenReturn("fileUrl");
        when(fileService.getImagePresignedUrl("coverFileName")).thenReturn("coverUrl");
        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(artist));
        when(albumRepository.findById(ALBUM_ID)).thenReturn(Optional.of(album));
        when(genreRepository.findAllById(List.of(GENRE_ID))).thenReturn(List.of(genre));
        when(songRepository.save(any(Song.class))).thenAnswer(args ->
        {
            Song song = args.getArgument(0);
            song.setId(SONG_ID);
            return song;
        });

        SongResponse response = songService.createSong(songRequest);

        verify(songRepository).save(any(Song.class));
        assertEquals(SONG_ID, response.id());
        assertEquals("title", response.title());
        assertEquals("artistNickname", response.artistNickname());
        assertEquals(ALBUM_ID, response.albumId());
        assertEquals("fileUrl", response.fileUrl());
        assertEquals("coverUrl", response.coverUrl());
        assertEquals(List.of("Rock"), response.genreNames());
    }

    @Test
    void createSong_withNonExistingArtist_throwsEntityNotFoundException() {
        SongRequest songRequest = new SongRequest("title", NON_EXISTING_ID, null, "fileUrl", "coverUrl", null);

        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.createSong(songRequest));
    }

    @Test
    void createSong_withNonExistingAlbum_throwsEntityNotFoundException() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);
        SongRequest songRequest = new SongRequest("title", ARTIST_ID, NON_EXISTING_ID, "fileUrl", "coverUrl", null);

        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(artist));
        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.createSong(songRequest));
    }

    @Test
    void createSong_withNonExistingGenres_throwsEntityNotFoundException() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);
        SongRequest songRequest = new SongRequest("title", ARTIST_ID, null, "fileUrl", "coverUrl", List.of(GENRE_ID, GENRE_ID_NEXT));

        when(artistRepository.findById(ARTIST_ID)).thenReturn(Optional.of(artist));
        when(genreRepository.findAllById(List.of(GENRE_ID, GENRE_ID_NEXT))).thenReturn(List.of());

        assertThrows(EntityNotFoundException.class, () -> songService.createSong(songRequest));
    }

    @Test
    void getSongById_withExistingId_returnsSongResponse() {
        Artist artist = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album album = new Album(ALBUM_ID, "albumTitle", artist, 2000, "coverFileName", null);
        Genre genre = new Genre(GENRE_ID, "Rock", null);
        Song song = new Song(SONG_ID, "title", artist, album, "fileName", "coverFileName", List.of(genre), null);

        when(fileService.getSongPresignedUrl("fileName")).thenReturn("fileUrl");
        when(fileService.getImagePresignedUrl("coverFileName")).thenReturn("coverUrl");
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        SongResponse response = songService.getSongById(song.getId());

        assertEquals(SONG_ID, response.id());
        assertEquals("title", response.title());
        assertEquals("artistNickname", response.artistNickname());
        assertEquals(ALBUM_ID, response.albumId());
        assertEquals("fileUrl", response.fileUrl());
        assertEquals("coverUrl", response.coverUrl());
        assertEquals(List.of("Rock"), response.genreNames());
    }

    @Test
    void getSongById_withNonExistingId_throwsEntityNotFoundException() {
        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.getSongById(NON_EXISTING_ID));
    }

    @Test
    void getAllSongs_withExistingSongs_returnsSongResponses() {
        Artist artist1 = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album album1 = new Album(ALBUM_ID, "albumTitle", artist1, 2000, "coverFileName", null);
        Genre genre1 = new Genre(GENRE_ID, "Rock", null);
        Song song1 = new Song(SONG_ID, "title", artist1, album1, "fileName", "coverFileName", List.of(genre1), null);

        Artist artist2 = new Artist(ARTIST_ID_NEXT, "artistNickname", null, null);
        Album album2 = new Album(ALBUM_ID_NEXT, "albumTitle", artist2, 2000, "coverFileName", null);
        Genre genre2 = new Genre(GENRE_ID_NEXT, "Rock", null);
        Song song2 = new Song(SONG_ID_NEXT, "title", artist2, album2, "fileName", "coverFileName", List.of(genre2), null);

        when(fileService.getSongPresignedUrl("fileName")).thenReturn("fileUrl");
        when(fileService.getImagePresignedUrl("coverFileName")).thenReturn("coverUrl");
        when(songRepository.findAll()).thenReturn(List.of(song1, song2));

        List<SongResponse> responses = songService.getAllSongs();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllSongs_withNonExistingSongs_returnsEmptyList() {
        when(songRepository.findAll()).thenReturn(List.of());

        List<SongResponse> responses = songService.getAllSongs();

        assertEquals(0, responses.size());
    }

    @Test
    void updateSong_withValidRequest_returnsUpdatedSongResponse() {
        Artist oldArtist = new Artist(ARTIST_ID, "artistNickname", null, null);
        Album oldAlbum = new Album(ALBUM_ID, "albumTitle", oldArtist, 2000, "coverUrl", null);
        Genre oldGenre = new Genre(GENRE_ID, "Rock", null);
        Song oldSong = new Song(SONG_ID, "title", oldArtist, oldAlbum, "fileUrl", "coverUrl", List.of(oldGenre), null);

        Artist newArtist = new Artist(ARTIST_ID_NEXT, "newArtistNickname", null, null);
        Album newAlbum = new Album(ALBUM_ID_NEXT, "newAlbumTitle", newArtist, 2000, "coverFileName", null);
        Genre newGenre = new Genre(GENRE_ID_NEXT, "Pop", null);
        SongUpdateRequest songRequest = new SongUpdateRequest("newTitle", ARTIST_ID_NEXT, ALBUM_ID_NEXT, "newFileName", "newCoverFileName", List.of(GENRE_ID_NEXT));

        when(fileService.getSongPresignedUrl("newFileName")).thenReturn("newFileUrl");
        when(fileService.getImagePresignedUrl("newCoverFileName")).thenReturn("newCoverUrl");
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(oldSong));
        when(artistRepository.findById(ARTIST_ID_NEXT)).thenReturn(Optional.of(newArtist));
        when(albumRepository.findById(ALBUM_ID_NEXT)).thenReturn(Optional.of(newAlbum));
        when(genreRepository.findAllById(List.of(GENRE_ID_NEXT))).thenReturn(List.of(newGenre));
        when(songRepository.save(any(Song.class))).thenAnswer(args -> args.getArgument(0));

        SongResponse response = songService.updateSong(SONG_ID, songRequest);


        verify(songRepository).save(any(Song.class));
        assertEquals(SONG_ID, response.id());
        assertEquals("newTitle", response.title());
        assertEquals("newArtistNickname", response.artistNickname());
        assertEquals(ALBUM_ID_NEXT, response.albumId());
        assertEquals("newFileUrl", response.fileUrl());
        assertEquals("newCoverUrl", response.coverUrl());
        assertEquals(List.of("Pop"), response.genreNames());
    }

    @Test
    void updateSong_withNonExistingId_throwsEntityNotFoundException() {
        SongUpdateRequest songRequest = new SongUpdateRequest("newTitle", null, null, null, null, null);

        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.updateSong(NON_EXISTING_ID, songRequest));
    }

    @Test
    void updateSong_withNonExistingArtistId_throwsEntityNotFoundException() {
        Song oldSong = new Song(SONG_ID, null, null, null, null, null, null, null);

        SongUpdateRequest songRequest = new SongUpdateRequest(null, NON_EXISTING_ID, null, null, null, null);

        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(oldSong));
        when(artistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.updateSong(SONG_ID, songRequest));
    }

    @Test
    void updateSong_withNonExistingAlbum_throwsEntityNotFoundException() {
        Artist oldArtist = new Artist(ARTIST_ID, null, null, null);
        Song oldSong = new Song(SONG_ID, null, oldArtist, null, null, null, null, null);

        SongUpdateRequest songRequest = new SongUpdateRequest(null, null, NON_EXISTING_ID, null, null, null);

        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(oldSong));
        when(albumRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> songService.updateSong(1L, songRequest));
    }

    @Test
    void updateSong_withNonExistingGenres_throwsEntityNotFoundException() {
        Artist oldArtist = new Artist(ARTIST_ID, null, null, null);
        Album oldAlbum = new Album(ALBUM_ID, null, oldArtist, null, null, null);
        Song oldSong = new Song(SONG_ID, null, oldArtist, oldAlbum, null, null, null, null);

        SongUpdateRequest songRequest = new SongUpdateRequest(null, null, null, null, null, List.of(NON_EXISTING_ID));

        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(oldSong));
        when(genreRepository.findAllById(List.of(NON_EXISTING_ID))).thenReturn(List.of());

        assertThrows(EntityNotFoundException.class, () -> songService.updateSong(SONG_ID, songRequest));
    }

    @Test
    void deleteSong_withExistingId_deletesSuccessfully() {
        when(songRepository.existsById(SONG_ID)).thenReturn(true);

        songService.deleteSong(SONG_ID);

        verify(songRepository).deleteById(SONG_ID);
    }

    @Test
    void deleteSong_withNonExistingId_throwsEntityNotFoundException() {
        when(songRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> songService.deleteSong(NON_EXISTING_ID));
    }
}
