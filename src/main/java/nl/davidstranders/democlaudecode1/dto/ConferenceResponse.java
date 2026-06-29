package nl.davidstranders.democlaudecode1.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ConferenceResponse(
    UUID id,
    String name,
    String location,
    LocalDate startDate,
    LocalDate endDate,
    String description,
    Integer maxAttendees
) {
}
