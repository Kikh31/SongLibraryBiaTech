package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Size;

import java.util.List;

public record SongUpdateRequest(
        String title,
        Long artistId,
        Long albumId,
        String fileUrl,
        String coverUrl,
        @Size(min = 1)
        List<Long> genresIds
) {}
