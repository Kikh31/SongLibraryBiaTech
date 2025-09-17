package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Size;

import java.util.List;

public record SongUpdateRequest(
        String title,
        Long artistId,
        Long albumId,
        String fileName,
        String coverFileName,
        @Size(min = 1)
        List<Long> genresIds
) {}
