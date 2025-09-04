package org.parnassolutions.songlibrarybiatech;

import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.SongRequest;
import org.parnassolutions.songlibrarybiatech.entity.Artist;
import org.parnassolutions.songlibrarybiatech.repository.ArtistRepository;
import org.parnassolutions.songlibrarybiatech.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
@RequiredArgsConstructor
public class SongLibraryBiaTechApplication implements CommandLineRunner {
    private final SongService songService;

    public static void main(String[] args) {
        SpringApplication.run(SongLibraryBiaTechApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        List<Long> genreIds = List.of(1L);
        SongRequest request = new SongRequest("song1", 1L, null, "fileUrl", "coverUrl", genreIds);
        //songService.createSong(request);
    }
}
