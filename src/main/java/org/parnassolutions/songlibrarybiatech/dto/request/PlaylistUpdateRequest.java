package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Size;

import java.util.List;

public record PlaylistUpdateRequest(
        String title,
        Long ownerId,
        @Size(min = 1)
        List<Long> songsIds
) {}
