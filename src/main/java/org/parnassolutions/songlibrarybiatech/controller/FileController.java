package org.parnassolutions.songlibrarybiatech.controller;

import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.service.FileService;
import org.parnassolutions.songlibrarybiatech.validation.FileExtension;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;

    @PostMapping(value = "/songs/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadSong(
            @RequestParam("file")
            @FileExtension(allowedExtensions = {".mp3", ".wav", ".flac"})
            MultipartFile file
    ) {
        String fileName = fileService.uploadSong(file);
        return ResponseEntity.ok(fileName);
    }

    @GetMapping("/songs/{fileName}")
    public ResponseEntity<Resource> getSong(@PathVariable String fileName) {
        InputStream is = fileService.getSong(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(new InputStreamResource(is));
    }

    @PostMapping(value = "/images/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadImage(
            @RequestParam("file")
            @FileExtension(allowedExtensions = {".png", ".jpg", ".jpeg"})
            MultipartFile file
    ) {
        String fileName = fileService.uploadImage(file);
        return ResponseEntity.ok(fileName);
    }

    @GetMapping("/images/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        InputStream is = fileService.getImage(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(new InputStreamResource(is));
    }
}
