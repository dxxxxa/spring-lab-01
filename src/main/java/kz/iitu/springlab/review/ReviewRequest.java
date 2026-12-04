package kz.iitu.springlab.review;

import jakarta.validation.constraints.*;

public record ReviewRequest(
    @NotBlank @Size(max = 1000) String content,
    @Min(1) @Max(5) int rating
) {}
