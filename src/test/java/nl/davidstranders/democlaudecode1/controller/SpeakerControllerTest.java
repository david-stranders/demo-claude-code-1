package nl.davidstranders.democlaudecode1.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.davidstranders.democlaudecode1.dto.SpeakerRequest;
import nl.davidstranders.democlaudecode1.dto.SpeakerResponse;
import nl.davidstranders.democlaudecode1.service.SpeakerService;
import nl.davidstranders.democlaudecode1.security.JwtService;
import nl.davidstranders.democlaudecode1.security.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = SpeakerController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
class SpeakerControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private SpeakerService speakerService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private JwtAuthenticationFilter jwtAuthenticationFilter;

  @Test
  void getAllSpeakers_shouldReturn200WithList() throws Exception {
    var speaker1 = new SpeakerResponse(
        UUID.randomUUID(), "John Doe", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );
    var speaker2 = new SpeakerResponse(
        UUID.randomUUID(), "Jane Smith", "Cloud specialist",
        "Cloud Inc", "https://example.com/jane.jpg"
    );

    when(speakerService.getAllSpeakers()).thenReturn(List.of(speaker1, speaker2));

    mockMvc.perform(get("/speakers"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("John Doe"))
        .andExpect(jsonPath("$[1].name").value("Jane Smith"));
  }

  @Test
  void getAllSpeakers_shouldReturn200WithEmptyList() throws Exception {
    when(speakerService.getAllSpeakers()).thenReturn(List.of());

    mockMvc.perform(get("/speakers"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void getSpeakerById_shouldReturn200WhenExists() throws Exception {
    var speakerId = UUID.randomUUID();
    var speaker = new SpeakerResponse(
        speakerId, "John Doe", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    when(speakerService.getSpeakerById(speakerId)).thenReturn(speaker);

    mockMvc.perform(get("/speakers/{id}", speakerId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(speakerId.toString()))
        .andExpect(jsonPath("$.name").value("John Doe"));
  }

  @Test
  void getSpeakerById_shouldReturn404WhenNotExists() throws Exception {
    var speakerId = UUID.randomUUID();

    when(speakerService.getSpeakerById(speakerId))
        .thenThrow(new SpeakerService.SpeakerNotFoundException(speakerId));

    mockMvc.perform(get("/speakers/{id}", speakerId))
        .andExpect(status().isNotFound());
  }

  @Test
  void createSpeaker_withValidRequest_shouldReturn201() throws Exception {
    var request = new SpeakerRequest(
        "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );
    var response = new SpeakerResponse(
        UUID.randomUUID(), "John Doe", "Java expert with 15 years of experience",
        "Tech Corp", "https://example.com/john.jpg"
    );

    when(speakerService.createSpeaker(any(SpeakerRequest.class))).thenReturn(response);

    mockMvc.perform(post("/speakers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("John Doe"))
        .andExpect(jsonPath("$.company").value("Tech Corp"));
  }

  @Test
  void createSpeaker_withMissingName_shouldReturn400() throws Exception {
    var request = new SpeakerRequest(
        null, "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    mockMvc.perform(post("/speakers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createSpeaker_withBlankName_shouldReturn400() throws Exception {
    var request = new SpeakerRequest(
        "", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    mockMvc.perform(post("/speakers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createSpeaker_withNullOptionalFields_shouldReturn201() throws Exception {
    var request = new SpeakerRequest("John Doe", null, null, null);
    var response = new SpeakerResponse(
        UUID.randomUUID(), "John Doe", null, null, null
    );

    when(speakerService.createSpeaker(any(SpeakerRequest.class))).thenReturn(response);

    mockMvc.perform(post("/speakers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("John Doe"));
  }

  @Test
  void updateSpeaker_withValidRequest_shouldReturn200() throws Exception {
    var speakerId = UUID.randomUUID();
    var request = new SpeakerRequest(
        "John Doe Updated", "Senior Java expert",
        "New Tech Corp", "https://example.com/john-new.jpg"
    );
    var response = new SpeakerResponse(
        speakerId, "John Doe Updated", "Senior Java expert",
        "New Tech Corp", "https://example.com/john-new.jpg"
    );

    when(speakerService.updateSpeaker(eq(speakerId), any(SpeakerRequest.class))).thenReturn(response);

    mockMvc.perform(put("/speakers/{id}", speakerId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("John Doe Updated"))
        .andExpect(jsonPath("$.company").value("New Tech Corp"));
  }

  @Test
  void updateSpeaker_withMissingName_shouldReturn400() throws Exception {
    var speakerId = UUID.randomUUID();
    var request = new SpeakerRequest(
        null, "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    mockMvc.perform(put("/speakers/{id}", speakerId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void updateSpeaker_whenNotExists_shouldReturn404() throws Exception {
    var speakerId = UUID.randomUUID();
    var request = new SpeakerRequest(
        "John Doe", "Java expert",
        "Tech Corp", "https://example.com/john.jpg"
    );

    when(speakerService.updateSpeaker(eq(speakerId), any(SpeakerRequest.class)))
        .thenThrow(new SpeakerService.SpeakerNotFoundException(speakerId));

    mockMvc.perform(put("/speakers/{id}", speakerId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound());
  }

  @Test
  void deleteSpeaker_shouldReturn204() throws Exception {
    var speakerId = UUID.randomUUID();

    doNothing().when(speakerService).deleteSpeaker(speakerId);

    mockMvc.perform(delete("/speakers/{id}", speakerId))
        .andExpect(status().isNoContent());
  }

  @Test
  void deleteSpeaker_whenNotExists_shouldReturn404() throws Exception {
    var speakerId = UUID.randomUUID();

    doThrow(new SpeakerService.SpeakerNotFoundException(speakerId))
        .when(speakerService).deleteSpeaker(speakerId);

    mockMvc.perform(delete("/speakers/{id}", speakerId))
        .andExpect(status().isNotFound());
  }

}
