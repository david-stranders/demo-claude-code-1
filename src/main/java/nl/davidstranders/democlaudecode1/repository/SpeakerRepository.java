package nl.davidstranders.democlaudecode1.repository;

import nl.davidstranders.democlaudecode1.entity.Speaker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SpeakerRepository extends JpaRepository<Speaker, UUID> {
}
