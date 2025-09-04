package org.parnassolutions.songlibrarybiatech.dto.response;

public record FieldErrorResponse(
        String field,
        String value,
        String reason
) {}