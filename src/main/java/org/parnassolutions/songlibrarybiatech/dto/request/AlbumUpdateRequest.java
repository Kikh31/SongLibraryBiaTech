package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record AlbumUpdateRequest(
        String title,

        Long artistId,

        @Min(1800)
        @Max(2100)
        Integer releaseYear,

        String coverFileName
) {}
