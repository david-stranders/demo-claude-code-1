package nl.davidstranders.democlaudecode1.mapper;

import nl.davidstranders.democlaudecode1.dto.ConferenceRequest;
import nl.davidstranders.democlaudecode1.dto.ConferenceResponse;
import nl.davidstranders.democlaudecode1.entity.Conference;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConferenceMapper {

  @Mapping(target = "id", ignore = true)
  Conference toEntity(ConferenceRequest request);

  ConferenceResponse toResponse(Conference conference);

}
