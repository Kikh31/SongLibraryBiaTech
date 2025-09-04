package org.parnassolutions.songlibrarybiatech.dto.response;

import java.util.List;

public record SongResponse(
        Long id,
        String title,
        String artistNickname,
        Long albumId,
        String fileUrl,
        String coverUrl,
        List<String> genreNames
) {}
