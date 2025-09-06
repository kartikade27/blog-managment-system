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
@Schema(description = "Represents a follow relationship between two users")
public class FollowDTO {

    @Schema(description = "ID of the user who is following", example = "101")
    private Long followerId;

    @Schema(description = "Name of the user who is following", example = "Alice")
    private String followerName;

    @Schema(description = "ID of the user being followed", example = "202")
    private Long followingId;

    @Schema(description = "Name of the user being followed", example = "Bob")
    private String followingName;
}
