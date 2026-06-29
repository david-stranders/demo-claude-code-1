package nl.davidstranders.democlaudecode1.service;

import nl.davidstranders.democlaudecode1.dto.SpeakerRequest;
import nl.davidstranders.democlaudecode1.dto.SpeakerResponse;
import nl.davidstranders.democlaudecode1.entity.Speaker;
import nl.davidstranders.democlaudecode1.mapper.SpeakerMapper;
import nl.davidstranders.democlaudecode1.repository.SpeakerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpeakerServiceTest {

  @Mock
  private SpeakerRepository speakerRepository;

  @Mock
  private SpeakerMapper speakerMapper;

  @InjectMocks
  private SpeakerService speakerService;

  @Test
  void getAllSpeakers_shouldReturnAllSpeakersAsResponses() {
    var speaker1 = new Speaker(
        UUID.randomUUID(), "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );
    var speaker2 = new Speaker(
        UUID.randomUUID(), "Jane Smith", "Cloud architecture specialist",
        "Cloud Inc", "https://example.com/jane.jpg"
    );

    when(speakerRepository.findAll()).thenReturn(List.of(speaker1, speaker2));
    when(speakerMapper.toResponse(speaker1)).thenReturn(
        new SpeakerResponse(
            speaker1.getId(), speaker1.getName(), speaker1.getBio(),
            speaker1.getCompany(), speaker1.getPhotoUrl()
        )
    );
    when(speakerMapper.toResponse(speaker2)).thenReturn(
        new SpeakerResponse(
            speaker2.getId(), speaker2.getName(), speaker2.getBio(),
            speaker2.getCompany(), speaker2.getPhotoUrl()
        )
    );

    var responses = speakerService.getAllSpeakers();

    assertThat(responses).hasSize(2);
    assertThat(responses.get(0).name()).isEqualTo("John Doe");
    assertThat(responses.get(1).name()).isEqualTo("Jane Smith");
  }

  @Test
  void getAllSpeakers_shouldReturnEmptyListWhenNoSpeakers() {
    when(speakerRepository.findAll()).thenReturn(List.of());

    var responses = speakerService.getAllSpeakers();

    assertThat(responses).isEmpty();
  }

  @Test
  void getSpeakerById_shouldReturnSpeakerWhenExists() {
    var id = UUID.randomUUID();
    var speaker = new Speaker(
        id, "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );
    var response = new SpeakerResponse(
        id, "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );

    when(speakerRepository.findById(id)).thenReturn(Optional.of(speaker));
    when(speakerMapper.toResponse(speaker)).thenReturn(response);

    var result = speakerService.getSpeakerById(id);

    assertThat(result.id()).isEqualTo(id);
    assertThat(result.name()).isEqualTo("John Doe");
  }

  @Test
  void getSpeakerById_shouldThrowExceptionWhenNotFound() {
    var id = UUID.randomUUID();

    when(speakerRepository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> speakerService.getSpeakerById(id))
        .isInstanceOf(SpeakerService.SpeakerNotFoundException.class)
        .hasMessageContaining("Speaker not found with id: " + id);
  }

  @Test
  void createSpeaker_shouldSaveAndReturnSpeakerResponse() {
    var request = new SpeakerRequest(
        "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );

    var speaker = new Speaker(
        null, "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );

    var savedSpeaker = new Speaker(
        UUID.randomUUID(), "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );

    var response = new SpeakerResponse(
        savedSpeaker.getId(), savedSpeaker.getName(), savedSpeaker.getBio(),
        savedSpeaker.getCompany(), savedSpeaker.getPhotoUrl()
    );

    when(speakerMapper.toEntity(request)).thenReturn(speaker);
    when(speakerRepository.save(speaker)).thenReturn(savedSpeaker);
    when(speakerMapper.toResponse(savedSpeaker)).thenReturn(response);

    var result = speakerService.createSpeaker(request);

    assertThat(result.id()).isNotNull();
    assertThat(result.name()).isEqualTo("John Doe");
    verify(speakerRepository).save(speaker);
  }

  @Test
  void updateSpeaker_shouldUpdateAndReturnSpeakerResponse() {
    var id = UUID.randomUUID();
    var existingSpeaker = new Speaker(
        id, "John Doe", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    var request = new SpeakerRequest(
        "John Doe Updated", "Java expert with 20 years of experience",
        "New Tech Corp", "https://example.com/john-new.jpg"
    );

    var updatedSpeaker = new Speaker(
        id, "John Doe Updated", "Java expert with 20 years of experience",
        "New Tech Corp", "https://example.com/john-new.jpg"
    );

    var response = new SpeakerResponse(
        id, "John Doe Updated", "Java expert with 20 years of experience",
        "New Tech Corp", "https://example.com/john-new.jpg"
    );

    when(speakerRepository.findById(id)).thenReturn(Optional.of(existingSpeaker));
    when(speakerRepository.save(existingSpeaker)).thenReturn(updatedSpeaker);
    when(speakerMapper.toResponse(updatedSpeaker)).thenReturn(response);

    var result = speakerService.updateSpeaker(id, request);

    assertThat(result.name()).isEqualTo("John Doe Updated");
    assertThat(result.bio()).isEqualTo("Java expert with 20 years of experience");
    verify(speakerRepository).save(existingSpeaker);
  }

  @Test
  void updateSpeaker_shouldThrowExceptionWhenNotFound() {
    var id = UUID.randomUUID();
    var request = new SpeakerRequest(
        "John Doe", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    when(speakerRepository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> speakerService.updateSpeaker(id, request))
        .isInstanceOf(SpeakerService.SpeakerNotFoundException.class)
        .hasMessageContaining("Speaker not found with id: " + id);
  }

  @Test
  void deleteSpeaker_shouldDeleteWhenExists() {
    var id = UUID.randomUUID();

    when(speakerRepository.existsById(id)).thenReturn(true);

    speakerService.deleteSpeaker(id);

    verify(speakerRepository).deleteById(id);
  }

  @Test
  void deleteSpeaker_shouldThrowExceptionWhenNotFound() {
    var id = UUID.randomUUID();

    when(speakerRepository.existsById(id)).thenReturn(false);

    assertThatThrownBy(() -> speakerService.deleteSpeaker(id))
        .isInstanceOf(SpeakerService.SpeakerNotFoundException.class)
        .hasMessageContaining("Speaker not found with id: " + id);
  }

}
