package nl.davidstranders.democlaudecode1.repository;

import nl.davidstranders.democlaudecode1.entity.Speaker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@org.springframework.test.context.ActiveProfiles("test")
class SpeakerRepositoryTest {

  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired
  private SpeakerRepository speakerRepository;

  @Test
  void findAll_shouldReturnAllSpeakers() {
    var speaker1 = new Speaker(
        null, "John Doe", "Expert in Spring Framework",
        "Spring Inc.", "https://example.com/john.jpg"
    );
    var speaker2 = new Speaker(
        null, "Jane Smith", "Java Champion",
        "Java Corp.", "https://example.com/jane.jpg"
    );

    speakerRepository.save(speaker1);
    speakerRepository.save(speaker2);

    var speakers = speakerRepository.findAll();

    assertThat(speakers).hasSize(2);
    assertThat(speakers).extracting(Speaker::getName)
        .containsExactlyInAnyOrder("John Doe", "Jane Smith");
  }

  @Test
  void save_shouldPersistSpeaker() {
    var speaker = new Speaker(
        null, "John Doe", "Expert in Spring Framework",
        "Spring Inc.", "https://example.com/john.jpg"
    );

    var savedSpeaker = speakerRepository.save(speaker);

    assertThat(savedSpeaker.getId()).isNotNull();
    assertThat(savedSpeaker.getName()).isEqualTo("John Doe");
    assertThat(savedSpeaker.getBio()).isEqualTo("Expert in Spring Framework");
    assertThat(savedSpeaker.getCompany()).isEqualTo("Spring Inc.");
    assertThat(savedSpeaker.getPhotoUrl()).isEqualTo("https://example.com/john.jpg");
  }

  @Test
  void save_shouldHandleNullOptionalFields() {
    var speaker = new Speaker(
        null, "John Doe", null, null, null
    );

    var savedSpeaker = speakerRepository.save(speaker);

    assertThat(savedSpeaker.getId()).isNotNull();
    assertThat(savedSpeaker.getName()).isEqualTo("John Doe");
    assertThat(savedSpeaker.getBio()).isNull();
    assertThat(savedSpeaker.getCompany()).isNull();
    assertThat(savedSpeaker.getPhotoUrl()).isNull();
  }

  @Test
  void findById_shouldReturnSpeakerWhenExists() {
    var speaker = new Speaker(
        null, "John Doe", "Expert in Spring Framework",
        "Spring Inc.", "https://example.com/john.jpg"
    );
    var saved = speakerRepository.save(speaker);

    var found = speakerRepository.findById(saved.getId());

    assertThat(found).isPresent();
    assertThat(found.get().getName()).isEqualTo("John Doe");
  }

  @Test
  void findById_shouldReturnEmptyWhenNotExists() {
    var found = speakerRepository.findById(java.util.UUID.randomUUID());

    assertThat(found).isEmpty();
  }

  @Test
  void deleteById_shouldRemoveSpeaker() {
    var speaker = new Speaker(
        null, "John Doe", "Expert in Spring Framework",
        "Spring Inc.", "https://example.com/john.jpg"
    );
    var saved = speakerRepository.save(speaker);

    speakerRepository.deleteById(saved.getId());

    var found = speakerRepository.findById(saved.getId());
    assertThat(found).isEmpty();
  }

}
