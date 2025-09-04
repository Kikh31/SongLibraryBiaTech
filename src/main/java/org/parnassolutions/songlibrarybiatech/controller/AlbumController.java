package org.parnassolutions.songlibrarybiatech.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.AlbumResponse;
import org.parnassolutions.songlibrarybiatech.service.AlbumService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
public class AlbumController {
    private final AlbumService albumService;

    @PostMapping
    public ResponseEntity<AlbumResponse> createAlbum(@RequestBody @Valid AlbumRequest request) {
        AlbumResponse albumResponse = albumService.createAlbum(request);
        return ResponseEntity.created(URI.create("/api/albums/" + albumResponse.id()))
                .body(albumResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlbumResponse> getAlbumById(@PathVariable Long id) {
        AlbumResponse albumResponse = albumService.getAlbumById(id);
        return ResponseEntity.ok(albumResponse);
    }

    @GetMapping
    public ResponseEntity<List<AlbumResponse>> getAllAlbums() {
        List<AlbumResponse> albumResponses = albumService.getAllAlbums();
        return ResponseEntity.ok(albumResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AlbumResponse> updateAlbum(@PathVariable Long id, @RequestBody @Valid AlbumUpdateRequest request) {
        AlbumResponse albumResponse = albumService.updateAlbum(id, request);
        return ResponseEntity.ok(albumResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlbum(@PathVariable Long id) {
        albumService.deleteAlbum(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{albumId}/songs/{songId}")
    public ResponseEntity<AlbumResponse> addSong(@PathVariable Long albumId, @PathVariable Long songId) {
        AlbumResponse albumResponse = albumService.addSongToAlbum(albumId, songId);
        return ResponseEntity.ok(albumResponse);
    }

    @DeleteMapping("/{albumId}/songs/{songId}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long albumId, @PathVariable Long songId) {
        albumService.removeSongFromAlbum(albumId, songId);
        return ResponseEntity.noContent().build();
    }
}
