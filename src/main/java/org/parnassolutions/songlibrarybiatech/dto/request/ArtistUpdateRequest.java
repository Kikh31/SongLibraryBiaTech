package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ArtistUpdateRequest(
        @NotBlank
        String nickname
) {}
