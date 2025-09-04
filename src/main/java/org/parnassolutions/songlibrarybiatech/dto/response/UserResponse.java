package org.parnassolutions.songlibrarybiatech.dto.response;

import java.util.List;

public record UserResponse(
        Long id,
        String email,
        String username,
        String profilePictureUrl,
        List<PlaylistResponse> playlists
) {}
