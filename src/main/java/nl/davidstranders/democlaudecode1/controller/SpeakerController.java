package nl.davidstranders.democlaudecode1.controller;

import io.micrometer.core.annotation.Timed;
import jakarta.validation.Valid;
import nl.davidstranders.democlaudecode1.dto.SpeakerRequest;
import nl.davidstranders.democlaudecode1.dto.SpeakerResponse;
import nl.davidstranders.democlaudecode1.service.SpeakerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/speakers")
public class SpeakerController {

  private final SpeakerService speakerService;

  public SpeakerController(SpeakerService speakerService) {
    this.speakerService = speakerService;
  }

  @GetMapping
  @Timed(value = "api.speakers.list", description = "Time taken to list all speakers")
  public ResponseEntity<List<SpeakerResponse>> getAllSpeakers() {
    var speakers = speakerService.getAllSpeakers();
    return ResponseEntity.ok(speakers);
  }

  @GetMapping("/{id}")
  @Timed(value = "api.speakers.get", description = "Time taken to get a speaker by ID")
  public ResponseEntity<SpeakerResponse> getSpeakerById(@PathVariable UUID id) {
    var speaker = speakerService.getSpeakerById(id);
    return ResponseEntity.ok(speaker);
  }

  @PostMapping
  @Timed(value = "api.speakers.create", description = "Time taken to create a speaker")
  public ResponseEntity<SpeakerResponse> createSpeaker(@Valid @RequestBody SpeakerRequest request) {
    var speaker = speakerService.createSpeaker(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(speaker);
  }

  @PutMapping("/{id}")
  @Timed(value = "api.speakers.update", description = "Time taken to update a speaker")
  public ResponseEntity<SpeakerResponse> updateSpeaker(
      @PathVariable UUID id,
      @Valid @RequestBody SpeakerRequest request) {
    var speaker = speakerService.updateSpeaker(id, request);
    return ResponseEntity.ok(speaker);
  }

  @DeleteMapping("/{id}")
  @Timed(value = "api.speakers.delete", description = "Time taken to delete a speaker")
  public ResponseEntity<Void> deleteSpeaker(@PathVariable UUID id) {
    speakerService.deleteSpeaker(id);
    return ResponseEntity.noContent().build();
  }

}
