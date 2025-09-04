package org.parnassolutions.songlibrarybiatech.dto.response;

import java.util.List;

public record ArtistResponse(
        Long id,
        String nickname,
        List<SongResponse> songs,
        List<AlbumResponse> albums
) {}
