package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PlaylistRequest(
        @NotBlank
        String title,

        @NotNull
        Long ownerId,

        @NotNull
        @Size(min = 1)
        List<Long> songsIds
) {}

