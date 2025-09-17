package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.AlbumUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.AlbumResponse;
import org.parnassolutions.songlibrarybiatech.entity.Album;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.entity.Song;
import org.parnassolutions.songlibrarybiatech.repository.AlbumRepository;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.repository.SongRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final SongService songService;
    private final SongRepository songRepository;
    private final FileService fileService;

    @Transactional
    public AlbumResponse createAlbum(AlbumRequest request) {
        Album album = albumRepository.save(mapAlbumRequestToEntity(request));
        return mapAlbumEntityToResponse(album);
    }

    @Transactional(readOnly = true)
    public AlbumResponse getAlbumById(Long id) {
        Album album = albumRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Album with id " + id + " not found"));

        return mapAlbumEntityToResponse(album);
    }

    @Transactional(readOnly = true)
    public List<AlbumResponse> getAllAlbums() {
        return albumRepository.findAll().stream()
                .map(this::mapAlbumEntityToResponse)
                .toList();
    }

    @Transactional
    public AlbumResponse updateAlbum(Long id, AlbumUpdateRequest request) {
        Album album = albumRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Album with id " + id + " not found"));

        if (request.title() != null) {
            album.setTitle(request.title());
        }

        if (request.artistId() != null) {
            Artist artist = artistRepository.findById(request.artistId()).orElseThrow(() ->
                    new EntityNotFoundException("Artist with id " + request.artistId() + " is not found"));

            album.setArtist(artist);
        }

        if (request.releaseYear() != null) {
            album.setReleaseYear(request.releaseYear());
        }

        if (request.coverFileName() != null) {
            album.setCoverFileName(request.coverFileName());
        }

        Album albumUpd = albumRepository.save(album);
        return mapAlbumEntityToResponse(albumUpd);
    }

    @Transactional
    public void deleteAlbum(Long id) {
        if (!albumRepository.existsById(id)) {
            throw new EntityNotFoundException("Album with id " + id + " not found");
        }

        albumRepository.deleteById(id);
    }

    @Transactional
    public AlbumResponse addSongToAlbum(Long albumId, Long songId) {
        Album album = albumRepository.findById(albumId).orElseThrow(() ->
                new EntityNotFoundException("Album with id " + albumId + " not found"));

        Song song = songRepository.findById(songId).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + songId + " not found"));


        if (song.getAlbum() != null && song.getAlbum().getId().equals(albumId)) {
            throw new EntityExistsException("Song with id " + songId + " already in album with id " + albumId);
        }

        song.setAlbum(album);
        songRepository.save(song);
        album.getSongs().add(song);

        return mapAlbumEntityToResponse(album);
    }

    @Transactional
    public void removeSongFromAlbum(Long albumId, Long songId) {
        Album album = albumRepository.findById(albumId).orElseThrow(() ->
                new EntityNotFoundException("Album with id " + albumId + " not found"));

        Song song = songRepository.findById(songId).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + songId + " not found"));

        if (song.getAlbum() != null && song.getAlbum().getId().equals(albumId)) {
            song.setAlbum(null);
            songRepository.save(song);
        }
    }

    private Album mapAlbumRequestToEntity(AlbumRequest request) {
        Artist artist = artistRepository.findById(request.artistId()).orElseThrow(() ->
                new EntityNotFoundException("Artist with id " + request.artistId() + " is not found"));

        Album album = new Album();
        album.setTitle(request.title());
        album.setArtist(artist);
        album.setReleaseYear(request.releaseYear());
        album.setCoverFileName(request.coverFileName());

        return album;
    }

    public AlbumResponse mapAlbumEntityToResponse(Album album) {
        return new AlbumResponse(
                album.getId(),
                album.getTitle(),
                album.getArtist().getNickname(),
                album.getReleaseYear(),
                album.getCoverFileName() != null ? fileService.getImagePresignedUrl(album.getCoverFileName()) : null,
                album.getSongs().stream()
                        .map(songService::mapSongEntityToResponse)
                        .toList()
        );
    }
}
