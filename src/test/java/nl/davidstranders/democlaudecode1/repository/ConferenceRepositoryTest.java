package nl.davidstranders.democlaudecode1.repository;

import nl.davidstranders.democlaudecode1.entity.Conference;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@org.springframework.test.context.ActiveProfiles("test")
class ConferenceRepositoryTest {

  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  private ConferenceRepository conferenceRepository;

  @Test
  void findAll_shouldReturnAllConferences() {
    var conference1 = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );
    var conference2 = new Conference(
        null, "Java Summit", "Berlin",
        LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 22),
        "Java technology summit", 300
    );

    conferenceRepository.save(conference1);
    conferenceRepository.save(conference2);

    var conferences = conferenceRepository.findAll();

    assertThat(conferences).hasSize(2);
    assertThat(conferences).extracting(Conference::getName)
        .containsExactlyInAnyOrder("Spring Conference", "Java Summit");
  }

  @Test
  void save_shouldPersistConference() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Annual Spring Framework conference", 500
    );

    var savedConference = conferenceRepository.save(conference);

    assertThat(savedConference.getId()).isNotNull();
    assertThat(savedConference.getName()).isEqualTo("Spring Conference");
    assertThat(savedConference.getLocation()).isEqualTo("Amsterdam");
    assertThat(savedConference.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 15));
    assertThat(savedConference.getEndDate()).isEqualTo(LocalDate.of(2026, 9, 17));
    assertThat(savedConference.getDescription()).isEqualTo("Annual Spring Framework conference");
    assertThat(savedConference.getMaxAttendees()).isEqualTo(500);
  }

  @Test
  void save_shouldHandleNullOptionalFields() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        null, null
    );

    var savedConference = conferenceRepository.save(conference);

    assertThat(savedConference.getId()).isNotNull();
    assertThat(savedConference.getName()).isEqualTo("Spring Conference");
    assertThat(savedConference.getDescription()).isNull();
    assertThat(savedConference.getMaxAttendees()).isNull();
  }

  @Test
  void save_shouldFailWhenNameIsNull() {
    var conference = new Conference(
        null, null, "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    assertThatThrownBy(() -> {
      conferenceRepository.save(conference);
      conferenceRepository.flush();
    }).isInstanceOf(Exception.class);
  }

  @Test
  void save_shouldFailWhenLocationIsNull() {
    var conference = new Conference(
        null, "Spring Conference", null,
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    assertThatThrownBy(() -> {
      conferenceRepository.save(conference);
      conferenceRepository.flush();
    }).isInstanceOf(Exception.class);
  }

  @Test
  void save_shouldFailWhenStartDateIsNull() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        null, LocalDate.of(2026, 9, 17),
        "Description", 500
    );

    assertThatThrownBy(() -> {
      conferenceRepository.save(conference);
      conferenceRepository.flush();
    }).isInstanceOf(Exception.class);
  }

  @Test
  void save_shouldFailWhenEndDateIsNull() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), null,
        "Description", 500
    );

    assertThatThrownBy(() -> {
      conferenceRepository.save(conference);
      conferenceRepository.flush();
    }).isInstanceOf(Exception.class);
  }

  @Test
  void findById_shouldReturnConferenceWhenExists() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );
    var saved = conferenceRepository.save(conference);

    var found = conferenceRepository.findById(saved.getId());

    assertThat(found).isPresent();
    assertThat(found.get().getName()).isEqualTo("Spring Conference");
  }

  @Test
  void findById_shouldReturnEmptyWhenNotExists() {
    var found = conferenceRepository.findById(java.util.UUID.randomUUID());

    assertThat(found).isEmpty();
  }

  @Test
  void deleteById_shouldRemoveConference() {
    var conference = new Conference(
        null, "Spring Conference", "Amsterdam",
        LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17),
        "Description", 500
    );
    var saved = conferenceRepository.save(conference);

    conferenceRepository.deleteById(saved.getId());

    var found = conferenceRepository.findById(saved.getId());
    assertThat(found).isEmpty();
  }

}
