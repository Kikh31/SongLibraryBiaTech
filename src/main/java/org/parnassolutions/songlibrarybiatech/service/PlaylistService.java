package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.PlaylistResponse;
import org.parnassolutions.songlibrarybiatech.entity.Playlist;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.entity.User;
import org.parnassolutions.songlibrarybiatech.repository.PlaylistRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.parnassolutions.songlibrarybiatech.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final SongService songService;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    @Transactional
    public PlaylistResponse createPlaylist(PlaylistRequest request) {
        Playlist playlist = playlistRepository.save(mapPlaylistRequestToEntity(request));
        return mapPlaylistEntityToResponse(playlist);
    }

    @Transactional(readOnly = true)
    public PlaylistResponse getPlaylistById(Long id) {
        Playlist playlist = playlistRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Playlist with id " + id + " not found"));

        return mapPlaylistEntityToResponse(playlist);
    }

    @Transactional(readOnly = true)
    public List<PlaylistResponse> getAllPlaylists() {
        return playlistRepository.findAll().stream()
                .map(this::mapPlaylistEntityToResponse)
                .toList();
    }

    @Transactional
    public PlaylistResponse updatePlaylist(Long id, PlaylistUpdateRequest request) {
        Playlist playlist = playlistRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Playlist with id " + id + " not found"));

        if (request.title() != null) {
            playlist.setTitle(request.title());
        }

        if (request.ownerId() != null) {
            User user = userRepository.findById(request.ownerId()).orElseThrow(() ->
                    new EntityNotFoundException("User with id " + request.ownerId() + " not found"));

            playlist.setOwner(user);
        }

        if (request.songsIds() != null) {
            List<Song> songs = songRepository.findAllById(request.songsIds());
            if (songs.size() != request.songsIds().size()) {
                throw new EntityNotFoundException("Some songs not found");
            }

            playlist.setSongs(songs);
        }

        Playlist playlistUpd = playlistRepository.save(playlist);
        return mapPlaylistEntityToResponse(playlistUpd);
    }

    @Transactional
    public void deletePlaylist(Long id) {
        if (!playlistRepository.existsById(id)) {
            throw new EntityNotFoundException("Playlist with id " + id + " not found");
        }

        playlistRepository.deleteById(id);
    }

    @Transactional
    public PlaylistResponse addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElseThrow(() ->
                new EntityNotFoundException("Playlist with id " + playlistId + " not found"));

        Song song = songRepository.findById(songId).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + songId + " not found"));

        if (playlist.getSongs().contains(song)) {
            throw new EntityExistsException("Song with id " + songId + " already in playlist with id " + playlistId);
        }

        playlist.getSongs().add(song);

        Playlist playlistUpd = playlistRepository.save(playlist);
        return mapPlaylistEntityToResponse(playlistUpd);
    }

    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElseThrow(() ->
                new EntityNotFoundException("Playlist with id " + playlistId + " not found"));

        Song song = songRepository.findById(songId).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + songId + " not found"));

        if (playlist.getSongs().contains(song)) {
            playlist.getSongs().remove(song);
            playlistRepository.save(playlist);
        }
    }

    private Playlist mapPlaylistRequestToEntity(PlaylistRequest request) {
        User user = userRepository.findById(request.ownerId()).orElseThrow(() ->
                new EntityNotFoundException("User with id " + request.ownerId() + " not found"));

        List<Song> songs = songRepository.findAllById(request.songsIds());
        if (songs.size() != request.songsIds().size()) {
            throw new EntityNotFoundException("Some songs not found");
        }

        Playlist playlist = new Playlist();
        playlist.setTitle(request.title());
        playlist.setOwner(user);
        playlist.setSongs(songs);

        return playlist;
    }

    public PlaylistResponse mapPlaylistEntityToResponse(Playlist playlist) {
        return new PlaylistResponse(
                playlist.getId(),
                playlist.getTitle(),
                playlist.getOwner().getId(),
                playlist.getSongs().stream()
                        .map(songService::mapSongEntityToResponse)
                        .toList()
        );
    }
}
