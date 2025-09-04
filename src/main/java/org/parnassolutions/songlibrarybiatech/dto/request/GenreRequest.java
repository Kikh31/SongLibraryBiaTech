package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.NotBlank;

public record GenreRequest(
        @NotBlank
        String name
) {}

