package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlbumRequest(
        @NotBlank
        String title,

        @NotNull
        Long artistId,

        @Min(1800)
        @Max(2100)
        Integer releaseYear,

        String coverFileName
) {}

