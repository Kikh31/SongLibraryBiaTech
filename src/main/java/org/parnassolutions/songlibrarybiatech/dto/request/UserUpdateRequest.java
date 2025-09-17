package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @Email
        String email,
        
        @Size(max = 20)
        String username,
        
        @Size(min = 6, max = 40)
        String password,

        String profilePictureFileName
) {}
