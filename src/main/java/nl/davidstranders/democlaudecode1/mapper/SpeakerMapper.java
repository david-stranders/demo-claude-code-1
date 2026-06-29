package nl.davidstranders.democlaudecode1.mapper;

import nl.davidstranders.democlaudecode1.dto.SpeakerRequest;
import nl.davidstranders.democlaudecode1.dto.SpeakerResponse;
import nl.davidstranders.democlaudecode1.entity.Speaker;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SpeakerMapper {

  @Mapping(target = "id", ignore = true)
  Speaker toEntity(SpeakerRequest request);

  SpeakerResponse toResponse(Speaker speaker);

}
