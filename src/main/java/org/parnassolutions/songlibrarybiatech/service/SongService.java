package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SongService {
    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final GenreRepository genreRepository;
    private final FileService fileService;

    @Transactional
    public SongResponse createSong(SongRequest request) {
        Song song = songRepository.save(mapSongRequestToEntity(request));
        return mapSongEntityToResponse(song);
    }

    @Transactional(readOnly = true)
    public SongResponse getSongById(Long id) {
        Song song = songRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + id + " not found"));

        return mapSongEntityToResponse(song);
    }

    @Transactional(readOnly = true)
    public List<SongResponse> getAllSongs() {
        return songRepository.findAll().stream()
                .map(this::mapSongEntityToResponse)
                .toList();
    }

    @Transactional
    public SongResponse updateSong(Long id, SongUpdateRequest request) {
        Song song = songRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Song with id " + id + " not found"));

        if (request.title() != null) {
            song.setTitle(request.title());
        }

        if (request.artistId() != null) {
            Artist artist = artistRepository.findById(request.artistId()).orElseThrow(() ->
                    new EntityNotFoundException("Artist with id " + request.artistId() + " is not found"));

            song.setArtist(artist);
        }

        if (request.albumId() != null) {
            Album album = albumRepository.findById(request.albumId()).orElseThrow(() ->
                    new EntityNotFoundException("Album with id " + request.albumId() + " is not found"));

            song.setAlbum(album);
        }

        if (request.fileName() != null) {
            song.setFileName(request.fileName());
        }

        if (request.coverFileName() != null) {
            song.setCoverFileName(request.coverFileName());
        }

        if (request.genresIds() != null) {
            List<Genre> genres = genreRepository.findAllById(request.genresIds());
            if (genres.size() != request.genresIds().size()) {
                throw new EntityNotFoundException("Some genres not found");
            }

            song.setGenres(genres);
        }

        Song songUpd = songRepository.save(song);
        return mapSongEntityToResponse(songUpd);
    }

    @Transactional
    public void deleteSong(Long id) {
        if (!songRepository.existsById(id)) {
            throw new EntityNotFoundException("Song with id " + id + " not found");
        }

        songRepository.deleteById(id);
    }

    private Song mapSongRequestToEntity(SongRequest request) {
        Artist artist = artistRepository.findById(request.artistId()).orElseThrow(() ->
                new EntityNotFoundException("Artist with id " + request.artistId() + " is not found"));

        Album album = null;
        if (request.albumId() != null) {
            album = albumRepository.findById(request.albumId()).orElseThrow(() ->
                    new EntityNotFoundException("Album with id " + request.albumId() + " is not found"));
        }

        List<Genre> genres = genreRepository.findAllById(request.genresIds());
        if (genres.size() != request.genresIds().size()) {
            throw new EntityNotFoundException("Some genres not found");
        }

        Song song = new Song();
        song.setTitle(request.title());
        song.setArtist(artist);
        song.setAlbum(album);
        song.setFileName(request.fileName());
        song.setCoverFileName(request.coverFileName());
        song.setGenres(genres);

        return song;
    }

    public SongResponse mapSongEntityToResponse(Song song) {
        return new SongResponse(
                song.getId(),
                song.getTitle(),
                song.getArtist().getNickname(),
                song.getAlbum() != null ? song.getAlbum().getId() : null,
                song.getFileName() != null ? fileService.getSongPresignedUrl(song.getFileName()) : null,
                song.getCoverFileName() != null ? fileService.getImagePresignedUrl(song.getCoverFileName()) : null,
                song.getGenres().stream()
                        .map(Genre::getName)
                        .toList()
        );
    }
}
