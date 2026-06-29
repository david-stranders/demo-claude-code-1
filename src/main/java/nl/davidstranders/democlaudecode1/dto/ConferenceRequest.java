package nl.davidstranders.democlaudecode1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ConferenceRequest(
    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Location is required")
    String location,

    @NotNull(message = "Start date is required")
    LocalDate startDate,

    @NotNull(message = "End date is required")
    LocalDate endDate,

    String description,
    Integer maxAttendees
) {
}
