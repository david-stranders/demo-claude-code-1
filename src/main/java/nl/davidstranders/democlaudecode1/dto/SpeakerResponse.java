package nl.davidstranders.democlaudecode1.dto;

import java.util.UUID;

public record SpeakerResponse(
    UUID id,
    String name,
    String bio,
    String company,
    String photoUrl
) {
}
