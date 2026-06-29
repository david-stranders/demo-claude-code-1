package nl.davidstranders.democlaudecode1.dto;

import jakarta.validation.constraints.NotBlank;

public record SpeakerRequest(
    @NotBlank(message = "Name is required")
    String name,

    String bio,

    String company,

    String photoUrl
) {
}
