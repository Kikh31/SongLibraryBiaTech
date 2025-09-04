package org.parnassolutions.songlibrarybiatech.dto.response;

import java.time.LocalDateTime;

public record ApiExceptionResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path
) {}
