package nl.davidstranders.democlaudecode1.controller;

import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import nl.davidstranders.democlaudecode1.dto.ConferenceRequest;
import nl.davidstranders.democlaudecode1.dto.ConferenceResponse;
import nl.davidstranders.democlaudecode1.service.ConferenceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/conferences")
public class ConferenceController {

  private final ConferenceService conferenceService;

  public ConferenceController(ConferenceService conferenceService) {
    this.conferenceService = conferenceService;
  }

  @GetMapping
  @Timed(value = "api.conferences.list", description = "Time taken to list all conferences")
  public ResponseEntity<List<ConferenceResponse>> getAllConferences() {
    var conferences = conferenceService.getAllConferences();
    return ResponseEntity.ok(conferences);
  }

  @PostMapping
  @Timed(value = "api.conferences.create", description = "Time taken to create a conference")
  public ResponseEntity<ConferenceResponse> createConference(@Valid @RequestBody ConferenceRequest request) {
    var conference = conferenceService.createConference(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(conference);
  }

}
