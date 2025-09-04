package org.parnassolutions.songlibrarybiatech.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.ArtistResponse;
import org.parnassolutions.songlibrarybiatech.service.ArtistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {
    private final ArtistService artistService;

    @PostMapping
    public ResponseEntity<ArtistResponse> createArtist(@RequestBody @Valid ArtistRequest request) {
        ArtistResponse artistResponse = artistService.createArtist(request);
        return ResponseEntity.created(URI.create("/api/artists/" + artistResponse.id()))
                .body(artistResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistResponse> getArtistById(@PathVariable Long id) {
        ArtistResponse artistResponse = artistService.getArtistById(id);
        return ResponseEntity.ok(artistResponse);
    }

    @GetMapping
    public ResponseEntity<List<ArtistResponse>> getAllArtists() {
        List<ArtistResponse> artistResponses = artistService.getAllArtists();
        return ResponseEntity.ok(artistResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ArtistResponse> updateArtist(@PathVariable Long id, @RequestBody @Valid ArtistUpdateRequest request) {
        ArtistResponse artistResponse = artistService.updateArtist(id, request);
        return ResponseEntity.ok(artistResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArtist(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}
