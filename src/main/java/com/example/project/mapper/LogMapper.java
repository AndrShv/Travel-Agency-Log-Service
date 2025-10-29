package com.example.project.mapper;

import com.example.project.dto.LogEntityDto;
import com.example.project.entity.LogEntity;
import com.example.project.event.LogEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface LogMapper {

    LogMapper INSTANCE = Mappers.getMapper(LogMapper.class);

    @Mapping(target = "id", ignore = true)
    LogEntity toEntity(LogEntityDto dto);
    LogEntityDto toDto(LogEntity entity);
    LogEntity toEntityFromEvent(LogEvent event);

}
