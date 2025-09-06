package com.blog.dto;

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
@Schema(description = "Represents a like action by a user on a post")
public class LikeDTO {

    @Schema(description = "Unique identifier for the like", example = "1001")
    private Long likeId;

    @Schema(description = "ID of the post that was liked", example = "501")
    private Long postId;

    @Schema(description = "ID of the user who liked the post", example = "300")
    private Long userId;
}
