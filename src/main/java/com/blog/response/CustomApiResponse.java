package com.blog.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Standard API response containing a message")
public class CustomApiResponse {

    @Schema(description = "Response message describing the outcome", example = "Post deleted successfully")
    private String message;
}
