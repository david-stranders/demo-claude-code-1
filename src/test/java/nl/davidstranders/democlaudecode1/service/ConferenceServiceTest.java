package nl.davidstranders.democlaudecode1.service;

import nl.davidstranders.democlaudecode1.dto.ConferenceRequest;
import nl.davidstranders.democlaudecode1.entity.Conference;
import nl.davidstranders.democlaudecode1.mapper.ConferenceMapper;
import nl.davidstranders.democlaudecode1.repository.ConferenceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConferenceServiceTest {

  @Mock
  private ConferenceRepository conferenceRepository;

  @Mock
  private ConferenceMapper conferenceMapper;

  @InjectMocks
  private ConferenceService conferenceService;

  @Test
  void getAllConferences_shouldReturnAllConferencesAsResponses() {
    var conference1 = new Conference(
        UUID.randomUUID(), "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );
    var conference2 = new Conference(
        UUID.randomUUID(), "Java Summit", "Berlin",
        LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 22),
        "Java technology summit", 300
    );

    when(conferenceRepository.findAll()).thenReturn(List.of(conference1, conference2));
    when(conferenceMapper.toResponse(conference1)).thenReturn(
        new nl.davidstranders.democlaudecode1.dto.ConferenceResponse(
            conference1.getId(), conference1.getName(), conference1.getLocation(),
            conference1.getStartDate(), conference1.getEndDate(),
            conference1.getDescription(), conference1.getMaxAttendees()
        )
    );
    when(conferenceMapper.toResponse(conference2)).thenReturn(
        new nl.davidstranders.democlaudecode1.dto.ConferenceResponse(
            conference2.getId(), conference2.getName(), conference2.getLocation(),
            conference2.getStartDate(), conference2.getEndDate(),
            conference2.getDescription(), conference2.getMaxAttendees()
        )
    );

    var responses = conferenceService.getAllConferences();

    assertThat(responses).hasSize(2);
    assertThat(responses.get(0).name()).isEqualTo("Spring Conference");
    assertThat(responses.get(1).name()).isEqualTo("Java Summit");
  }

  @Test
  void getAllConferences_shouldReturnEmptyListWhenNoConferences() {
    when(conferenceRepository.findAll()).thenReturn(List.of());

    var responses = conferenceService.getAllConferences();

    assertThat(responses).isEmpty();
  }

  @Test
  void createConference_shouldSaveAndReturnConferenceResponse() {
    var request = new ConferenceRequest(
        "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );

    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );

    var savedConference = new Conference(
        UUID.randomUUID(), "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );

    var response = new nl.davidstranders.democlaudecode1.dto.ConferenceResponse(
        savedConference.getId(), savedConference.getName(), savedConference.getLocation(),
        savedConference.getStartDate(), savedConference.getEndDate(),
        savedConference.getDescription(), savedConference.getMaxAttendees()
    );

    when(conferenceMapper.toEntity(request)).thenReturn(conference);
    when(conferenceRepository.save(conference)).thenReturn(savedConference);
    when(conferenceMapper.toResponse(savedConference)).thenReturn(response);

    var result = conferenceService.createConference(request);

    assertThat(result.id()).isNotNull();
    assertThat(result.name()).isEqualTo("Spring Conference");
    verify(conferenceRepository).save(conference);
  }

}
