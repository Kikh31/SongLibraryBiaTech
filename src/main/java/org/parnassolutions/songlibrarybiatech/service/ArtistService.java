package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.ArtistUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.ArtistResponse;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistService {
    private final ArtistRepository artistRepository;
    private final SongService songService;
    private final AlbumService albumService;

    @Transactional
    public ArtistResponse createArtist(ArtistRequest request) {
        Artist artist = artistRepository.save(mapArtistRequestToEntity(request));
        return mapArtistEntityToResponse(artist);
    }

    @Transactional(readOnly = true)
    public ArtistResponse getArtistById(Long id) {
        Artist artist = artistRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Artist with id " + id + " not found"));

        return mapArtistEntityToResponse(artist);
    }

    @Transactional(readOnly = true)
    public List<ArtistResponse> getAllArtists() {
        return artistRepository.findAll().stream()
                .map(this::mapArtistEntityToResponse)
                .toList();
    }

    @Transactional
    public ArtistResponse updateArtist(Long id, ArtistUpdateRequest request) {
        Artist artist = artistRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Artist with id " + id + " not found"));

        if(request.nickname() != null) {
            artist.setNickname(request.nickname());
        }

        return mapArtistEntityToResponse(artist);
    }

    @Transactional
    public void deleteArtist(Long id) {
        if(!artistRepository.existsById(id)) {
            throw new EntityNotFoundException("Artist with id " + id + " not found");
        }

        artistRepository.deleteById(id);
    }

    private Artist mapArtistRequestToEntity(ArtistRequest request) {
        Artist artist = new Artist();
        artist.setNickname(request.nickname());

        return artist;
    }

    public ArtistResponse mapArtistEntityToResponse(Artist artist) {
        return new ArtistResponse(
                artist.getId(),
                artist.getNickname(),
                artist.getSongs().stream()
                        .map(songService::mapSongEntityToResponse)
                        .toList(),
                artist.getAlbums().stream()
                        .map(albumService::mapAlbumEntityToResponse)
                        .toList()
        );
    }
}
