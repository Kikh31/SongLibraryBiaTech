package org.parnassolutions.songlibrarybiatech.dto.response;

import java.util.List;

public record PlaylistResponse(
        Long id,
        String title,
        Long ownerId,
        List<SongResponse> songs
) {}
