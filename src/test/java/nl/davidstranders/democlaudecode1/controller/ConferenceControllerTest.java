package nl.davidstranders.democlaudecode1.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.davidstranders.democlaudecode1.dto.ConferenceRequest;
import nl.davidstranders.democlaudecode1.dto.ConferenceResponse;
import nl.davidstranders.democlaudecode1.service.ConferenceService;
import nl.davidstranders.democlaudecode1.security.JwtService;
import nl.davidstranders.democlaudecode1.security.JwtAuthenticationFilter;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
    controllers = ConferenceController.class,
    excludeAutoConfiguration = {SecurityAutoConfiguration.class, SecurityFilterAutoConfiguration.class}
)
class ConferenceControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private ConferenceService conferenceService;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private JwtAuthenticationFilter jwtAuthenticationFilter;

  @Test
  void getAllConferences_shouldReturn200WithList() throws Exception {
    var conference1 = new ConferenceResponse(
        UUID.randomUUID(), "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );
    var conference2 = new ConferenceResponse(
        UUID.randomUUID(), "Java Summit", "Berlin",
        LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 22),
        "Description", 300
    );

    when(conferenceService.getAllConferences()).thenReturn(List.of(conference1, conference2));

    mockMvc.perform(get("/conferences"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].name").value("Spring Conference"))
        .andExpect(jsonPath("$[1].name").value("Java Summit"));
  }

  @Test
  void getAllConferences_shouldReturn200WithEmptyList() throws Exception {
    when(conferenceService.getAllConferences()).thenReturn(List.of());

    mockMvc.perform(get("/conferences"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void createConference_withValidRequest_shouldReturn201() throws Exception {
    var request = new ConferenceRequest(
        "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );
    var response = new ConferenceResponse(
        UUID.randomUUID(), "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );

    when(conferenceService.createConference(any(ConferenceRequest.class))).thenReturn(response);

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Spring Conference"))
        .andExpect(jsonPath("$.location").value("Amsterdam"));
  }

  @Test
  void createConference_withMissingName_shouldReturn400() throws Exception {
    var request = new ConferenceRequest(
        null, "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createConference_withBlankName_shouldReturn400() throws Exception {
    var request = new ConferenceRequest(
        "", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createConference_withMissingLocation_shouldReturn400() throws Exception {
    var request = new ConferenceRequest(
        "Spring Conference", null,
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createConference_withMissingStartDate_shouldReturn400() throws Exception {
    var request = new ConferenceRequest(
        "Spring Conference", "Amsterdam",
        null, LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createConference_withMissingEndDate_shouldReturn400() throws Exception {
    var request = new ConferenceRequest(
        "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), null,
        "Description", 500
    );

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createConference_withNullOptionalFields_shouldReturn201() throws Exception {
    var request = new ConferenceRequest(
        "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        null, null
    );
    var response = new ConferenceResponse(
        UUID.randomUUID(), "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        null, null
    );

    when(conferenceService.createConference(any(ConferenceRequest.class))).thenReturn(response);

    mockMvc.perform(post("/conferences")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Spring Conference"));
  }

}
