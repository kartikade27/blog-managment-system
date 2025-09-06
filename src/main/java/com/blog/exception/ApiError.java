package com.blog.exception;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) 
public class ApiError {

    private final Instant timestamp;

    private final int status;

    private final String error;

    private final String message;

    private final String path;

    @Builder.Default
    private final Map<String, String> validationErrors = null; 
}
