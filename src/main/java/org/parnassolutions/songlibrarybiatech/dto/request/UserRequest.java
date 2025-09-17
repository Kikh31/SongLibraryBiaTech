package org.parnassolutions.songlibrarybiatech.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(max = 20)
        String username,

        @NotBlank
        @Size(min = 6, max = 40)
        String password,

        String profilePictureFileName
) {}

