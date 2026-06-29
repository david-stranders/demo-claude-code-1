package nl.davidstranders.democlaudecode1.service;

import nl.davidstranders.democlaudecode1.dto.ConferenceRequest;
import nl.davidstranders.democlaudecode1.dto.ConferenceResponse;
import nl.davidstranders.democlaudecode1.mapper.ConferenceMapper;
import nl.davidstranders.democlaudecode1.repository.ConferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ConferenceService {

  private final ConferenceRepository conferenceRepository;
  private final ConferenceMapper conferenceMapper;

  public ConferenceService(ConferenceRepository conferenceRepository, ConferenceMapper conferenceMapper) {
    this.conferenceRepository = conferenceRepository;
    this.conferenceMapper = conferenceMapper;
  }

  public List<ConferenceResponse> getAllConferences() {
    return conferenceRepository.findAll()
        .stream()
        .map(conferenceMapper::toResponse)
        .toList();
  }

  public ConferenceResponse createConference(ConferenceRequest request) {
    var conference = conferenceMapper.toEntity(request);
    var savedConference = conferenceRepository.save(conference);
    return conferenceMapper.toResponse(savedConference);
  }

}
