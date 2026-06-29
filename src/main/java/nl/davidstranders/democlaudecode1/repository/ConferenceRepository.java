package nl.davidstranders.democlaudecode1.repository;

import nl.davidstranders.democlaudecode1.entity.Conference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ConferenceRepository extends JpaRepository<Conference, UUID> {
}
