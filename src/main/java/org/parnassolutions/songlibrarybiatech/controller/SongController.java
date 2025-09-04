package org.parnassolutions.songlibrarybiatech.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.SongRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.SongUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.SongResponse;
import org.parnassolutions.songlibrarybiatech.service.SongService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {
    private final SongService songService;

    @PostMapping
    public ResponseEntity<SongResponse> createSong(@RequestBody @Valid SongRequest request) {
        SongResponse songResponse = songService.createSong(request);
        return ResponseEntity.created(URI.create("/api/songs/" + songResponse.id()))
                .body(songResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getSongById(@PathVariable Long id) {
        SongResponse songResponse = songService.getSongById(id);
        return ResponseEntity.ok(songResponse);
    }

    @GetMapping
    public ResponseEntity<List<SongResponse>> getAllSongs() {
        List<SongResponse> songResponses = songService.getAllSongs();
        return ResponseEntity.ok(songResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SongResponse> updateSong(@PathVariable Long id, @RequestBody @Valid SongUpdateRequest request) {
        SongResponse songResponse = songService.updateSong(id, request);
        return ResponseEntity.ok(songResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) {
        songService.deleteSong(id);
        return ResponseEntity.noContent().build();
    }
}
