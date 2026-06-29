package nl.davidstranders.democlaudecode1.service;

import nl.davidstranders.democlaudecode1.dto.SpeakerRequest;
import nl.davidstranders.democlaudecode1.dto.SpeakerResponse;
import nl.davidstranders.democlaudecode1.entity.Speaker;
import nl.davidstranders.democlaudecode1.mapper.SpeakerMapper;
import nl.davidstranders.democlaudecode1.repository.SpeakerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SpeakerService {

  private final SpeakerRepository speakerRepository;
  private final SpeakerMapper speakerMapper;

  public SpeakerService(SpeakerRepository speakerRepository, SpeakerMapper speakerMapper) {
    this.speakerRepository = speakerRepository;
    this.speakerMapper = speakerMapper;
  }

  public List<SpeakerResponse> getAllSpeakers() {
    return speakerRepository.findAll()
        .stream()
        .map(speakerMapper::toResponse)
        .toList();
  }

  public SpeakerResponse getSpeakerById(UUID id) {
    var speaker = speakerRepository.findById(id)
        .orElseThrow(() -> new SpeakerNotFoundException(id));
    return speakerMapper.toResponse(speaker);
  }

  public SpeakerResponse createSpeaker(SpeakerRequest request) {
    var speaker = speakerMapper.toEntity(request);
    var savedSpeaker = speakerRepository.save(speaker);
    return speakerMapper.toResponse(savedSpeaker);
  }

  public SpeakerResponse updateSpeaker(UUID id, SpeakerRequest request) {
    var speaker = speakerRepository.findById(id)
        .orElseThrow(() -> new SpeakerNotFoundException(id));

    speaker.setName(request.name());
    speaker.setBio(request.bio());
    speaker.setCompany(request.company());
    speaker.setPhotoUrl(request.photoUrl());

    var updatedSpeaker = speakerRepository.save(speaker);
    return speakerMapper.toResponse(updatedSpeaker);
  }

  public void deleteSpeaker(UUID id) {
    if (!speakerRepository.existsById(id)) {
      throw new SpeakerNotFoundException(id);
    }
    speakerRepository.deleteById(id);
  }

  public static class SpeakerNotFoundException extends RuntimeException {
    public SpeakerNotFoundException(UUID id) {
      super("Speaker not found with id: " + id);
    }
  }

}
