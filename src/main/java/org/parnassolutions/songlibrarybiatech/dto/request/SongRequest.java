package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SongRequest(
        @NotBlank
        String title,

        @NotNull
        Long artistId,

        Long albumId,

        @NotBlank
        String fileUrl,

        String coverUrl,

        @NotNull
        @Size(min = 1)
        List<Long> genresIds
        ) {
}

