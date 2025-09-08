package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.PlaylistResponse;
import org.parnassolutions.songlibrarybiatech.dto.response.SongResponse;
import org.parnassolutions.songlibrarybiatech.entity.Playlist;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.entity.User;
import org.parnassolutions.songlibrarybiatech.repository.PlaylistRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.parnassolutions.songlibrarybiatech.repository.UserRepository;
import org.parnassolutions.songlibrarybiatech.service.PlaylistService;
import org.parnassolutions.songlibrarybiatech.service.SongService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {
    private static final Long PLAYLIST_ID = 1L;
    private static final Long USER_ID = 10L;
    private static final Long USER_ID_NEXT = 11L;
    private static final Long SONG_ID = 100L;
    private static final Long NON_EXISTING_ID = 9999L;

    @Mock
    private PlaylistRepository playlistRepository;

    @Mock
    private SongRepository songRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SongService songService;

    @InjectMocks
    private PlaylistService playlistService;

    @Test
    void createPlaylist_withValidRequest_returnsPlaylistResponse() {
        User user = new User(USER_ID, null, null, null, null, null);
        Song song = new Song(SONG_ID, null, null, null, null, null, null, null);
        PlaylistRequest playlistRequest = new PlaylistRequest("playlistTitle", USER_ID, List.of(SONG_ID));

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(songRepository.findAllById(List.of(SONG_ID))).thenReturn(List.of(song));
        when(playlistRepository.save(any(Playlist.class))).thenAnswer(args ->
        {
            Playlist playlist = args.getArgument(0);
            playlist.setId(PLAYLIST_ID);
            return playlist;
        });
        when(songService.mapSongEntityToResponse(any(Song.class))).thenAnswer(args ->
        {
            Song s = args.getArgument(0);
            return new SongResponse(
                    s.getId(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
        });

        PlaylistResponse response = playlistService.createPlaylist(playlistRequest);

        verify(playlistRepository).save(any(Playlist.class));
        assertEquals(PLAYLIST_ID, response.id());
        assertEquals("playlistTitle", response.title());
        assertEquals(USER_ID, response.ownerId());
        assertEquals(1, response.songs().size());
    }

    @Test
    void createPlaylist_withNonExistingOwnerId_throwsEntityNotFoundException() {
        PlaylistRequest playlistRequest = new PlaylistRequest(null, NON_EXISTING_ID, null);

        when(userRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.createPlaylist(playlistRequest));
    }

    @Test
    void createPlaylist_withNonExistingSongIds_throwsEntityNotFoundException() {
        User user = new User(USER_ID, null, null, null, null, null);
        PlaylistRequest playlistRequest = new PlaylistRequest(null, USER_ID, List.of(NON_EXISTING_ID));

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(songRepository.findAllById(List.of(NON_EXISTING_ID))).thenReturn(List.of());

        assertThrows(EntityNotFoundException.class, () -> playlistService.createPlaylist(playlistRequest));
    }

    @Test
    void getPlaylistById_withExistingId_returnsPlaylistResponse() {
        User user = new User(USER_ID, null, null, null, null, null);
        Playlist playlist = new Playlist(PLAYLIST_ID, "playlistTitle", user, List.of());

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));

        PlaylistResponse response = playlistService.getPlaylistById(PLAYLIST_ID);

        assertEquals(PLAYLIST_ID, response.id());
        assertEquals("playlistTitle", response.title());
        assertEquals(USER_ID, response.ownerId());
    }

    @Test
    void getPlaylistById_withNonExistingId_throwsEntityNotFoundException() {
        when(playlistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.getPlaylistById(NON_EXISTING_ID));
    }

    @Test
    void getAllPlaylists_withExistingPlaylists_returnsPlaylistResponses() {
        User user = new User(USER_ID, null, null, null, null, null);
        Playlist playlist1 = new Playlist(1L, null, user, List.of());
        Playlist playlist2 = new Playlist(2L, null, user, List.of());

        when(playlistRepository.findAll()).thenReturn(List.of(playlist1, playlist2));

        List<PlaylistResponse> responses = playlistService.getAllPlaylists();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllPlaylists_withNonExistingPlaylists_returnsPlaylistResponses() {
        when(playlistRepository.findAll()).thenReturn(List.of());

        List<PlaylistResponse> responses = playlistService.getAllPlaylists();

        assertEquals(0, responses.size());
    }

    @Test
    void updatePlaylist_withValidRequest_returnsUpdatedPlaylistResponse() {
        User oldUser = new User(USER_ID, null, null, null, null, null);
        Playlist oldPlaylist = new Playlist(PLAYLIST_ID, "oldPlaylistTitle", oldUser, List.of());

        Song newSong = new Song(SONG_ID, null, null, null, null, null, null, null);
        User newUser = new User(USER_ID_NEXT, null, null, null, null, null);
        PlaylistUpdateRequest playlistRequest = new PlaylistUpdateRequest("newPlaylistTitle", USER_ID_NEXT, List.of(SONG_ID));

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(oldPlaylist));
        when(userRepository.findById(USER_ID_NEXT)).thenReturn(Optional.of(newUser));
        when(songRepository.findAllById(List.of(SONG_ID))).thenReturn(List.of(newSong));
        when(songService.mapSongEntityToResponse(any(Song.class))).thenAnswer(args ->
        {
            Song s = args.getArgument(0);
            return new SongResponse(
                    s.getId(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
        });
        when(playlistRepository.save(any(Playlist.class))).thenAnswer(args -> args.getArgument(0));

        PlaylistResponse response = playlistService.updatePlaylist(PLAYLIST_ID, playlistRequest);

        verify(playlistRepository).save(any(Playlist.class));
        assertEquals(PLAYLIST_ID, response.id());
        assertEquals("newPlaylistTitle", response.title());
        assertEquals(USER_ID_NEXT, response.ownerId());
        assertEquals(1, response.songs().size());
    }

    @Test
    void updatePlaylist_withNonExistingId_throwsEntityNotFoundException() {
        PlaylistUpdateRequest playlistRequest = new PlaylistUpdateRequest("newPlaylistTitle", null, null);

        when(playlistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.updatePlaylist(NON_EXISTING_ID, playlistRequest));
    }

    @Test
    void updatePlaylist_withNonExistingOwnerId_throwsEntityNotFoundException() {
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, null);
        PlaylistUpdateRequest playlistRequest = new PlaylistUpdateRequest(null, NON_EXISTING_ID, null);

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(userRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.updatePlaylist(PLAYLIST_ID, playlistRequest));
    }

    @Test
    void updatePlaylist_withNonExistingSongIds_throwsEntityNotFoundException() {
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, null);
        User user = new User(USER_ID, null, null, null, null, null);
        PlaylistUpdateRequest playlistRequest = new PlaylistUpdateRequest(null, USER_ID, List.of(NON_EXISTING_ID));

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(songRepository.findAllById(List.of(NON_EXISTING_ID))).thenReturn(List.of());

        assertThrows(EntityNotFoundException.class, () -> playlistService.updatePlaylist(PLAYLIST_ID, playlistRequest));
    }

    @Test
    void deletePlaylist_withExistingId_deletesSuccessfully() {
        when(playlistRepository.existsById(PLAYLIST_ID)).thenReturn(true);

        playlistService.deletePlaylist(PLAYLIST_ID);

        verify(playlistRepository).deleteById(PLAYLIST_ID);
    }

    @Test
    void deletePlaylist_withNonExistingId_throwsEntityNotFoundException() {
        when(playlistRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> playlistService.deletePlaylist(NON_EXISTING_ID));
    }

    @Test
    void addSongToPlaylist_withExistingIds_returnsPlaylistResponseWithSong() {
        Song song = new Song(SONG_ID, null, null, null, null, null, null, null);
        User user = new User(USER_ID, null, null, null, null, null);
        Playlist playlist = new Playlist(PLAYLIST_ID, null, user, new ArrayList<>());

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));
        when(playlistRepository.save(any(Playlist.class))).thenAnswer(args -> args.getArgument(0));
        when(songService.mapSongEntityToResponse(any(Song.class))).thenAnswer(args -> {
            Song s = args.getArgument(0);
            return new SongResponse(
                    s.getId(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
        });

        PlaylistResponse response = playlistService.addSongToPlaylist(PLAYLIST_ID, SONG_ID);

        verify(playlistRepository).save(any(Playlist.class));
        assertEquals(1, response.songs().size());
        assertEquals(SONG_ID, response.songs().getFirst().id());
    }

    @Test
    void addSongToPlaylist_withNonExistingPlaylistId_throwsEntityNotFoundException() {
        when(playlistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.addSongToPlaylist(NON_EXISTING_ID, SONG_ID));
    }

    @Test
    void addSongToPlaylist_withNonExistingSongId_throwsEntityNotFoundException() {
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, new ArrayList<>());

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.addSongToPlaylist(PLAYLIST_ID, NON_EXISTING_ID));
    }

    @Test
    void addSongToPlaylist_whenSongAlreadyInPlaylist_throwsEntityExistsException() {
        Song song = new Song(SONG_ID, null, null, null, null, null, null, null);
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, List.of(song));

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        assertThrows(EntityExistsException.class, () -> playlistService.addSongToPlaylist(PLAYLIST_ID, SONG_ID));
    }

    @Test
    void removeSongFromPlaylist_withExistingIds_removesSuccessfully() {
        Song song = new Song(SONG_ID, null, null, null, null, null, null, null);
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, new ArrayList<>(List.of(song)));

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        playlistService.removeSongFromPlaylist(PLAYLIST_ID, SONG_ID);

        verify(playlistRepository).save(any(Playlist.class));
        assertFalse(playlist.getSongs().contains(song));
    }

    @Test
    void removeSongFromPlaylist_withNonExistingPlaylistId_throwsEntityNotFoundException() {
        when(playlistRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.removeSongFromPlaylist(NON_EXISTING_ID, SONG_ID));
    }

    @Test
    void removeSongFromPlaylist_withNonExistingSongId_throwsEntityNotFoundException() {
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, null);

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> playlistService.removeSongFromPlaylist(PLAYLIST_ID, NON_EXISTING_ID));
    }

    @Test
    void removeSongFromPlaylist_whenSongNotInPlaylist_doesNothing() {
        Song song = new Song(SONG_ID, null, null, null, null, null, null, null);
        Playlist playlist = new Playlist(PLAYLIST_ID, null, null, List.of());

        when(playlistRepository.findById(PLAYLIST_ID)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(SONG_ID)).thenReturn(Optional.of(song));

        playlistService.removeSongFromPlaylist(PLAYLIST_ID, SONG_ID);

        verify(playlistRepository, never()).save(any(Playlist.class));
    }
}
