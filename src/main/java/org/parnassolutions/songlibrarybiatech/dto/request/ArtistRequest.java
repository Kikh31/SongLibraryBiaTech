package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ArtistRequest(
        @NotBlank
        String nickname
) {}

