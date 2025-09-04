package org.parnassolutions.songlibrarybiatech.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.PlaylistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.PlaylistResponse;
import org.parnassolutions.songlibrarybiatech.service.PlaylistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {
    private final PlaylistService playlistService;

    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(@RequestBody @Valid PlaylistRequest request) {
        PlaylistResponse playlistResponse = playlistService.createPlaylist(request);
        return ResponseEntity.created(URI.create("/api/playlists/" + playlistResponse.id()))
                .body(playlistResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponse> getPlaylistById(@PathVariable Long id) {
        PlaylistResponse playlistResponse = playlistService.getPlaylistById(id);
        return ResponseEntity.ok(playlistResponse);
    }

    @GetMapping
    public ResponseEntity<List<PlaylistResponse>> getPlaylists() {
        List<PlaylistResponse> playlistResponses = playlistService.getAllPlaylists();
        return ResponseEntity.ok(playlistResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PlaylistResponse> updatePlaylist(@PathVariable Long id, @RequestBody @Valid PlaylistUpdateRequest request) {
        PlaylistResponse playlistResponse = playlistService.updatePlaylist(id, request);
        return ResponseEntity.ok(playlistResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long id) {
        playlistService.deletePlaylist(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<PlaylistResponse> addSong(@PathVariable Long playlistId, @PathVariable Long songId) {
        PlaylistResponse playlistResponse = playlistService.addSongToPlaylist(playlistId, songId);
        return ResponseEntity.ok(playlistResponse);
    }

    @DeleteMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<Void> removeSong(@PathVariable Long playlistId, @PathVariable Long songId) {
        playlistService.removeSongFromPlaylist(playlistId, songId);
        return ResponseEntity.noContent().build();
    }
}
