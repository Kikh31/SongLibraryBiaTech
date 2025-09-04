package org.parnassolutions.songlibrarybiatech.dto.response;

import java.util.List;

public record AlbumResponse(
        Long id,
        String title,
        String artistNickname,
        Integer releaseYear,
        String coverUrl,
        List<SongResponse> songs
) {
}
