package com.example.project.mapper;

import com.example.project.dto.LogEntityDto;
import com.example.project.entity.LogEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface LogMapper {

    LogMapper INSTANCE = Mappers.getMapper(LogMapper.class);

    @Mapping(target = "id", ignore = true)
    LogEntity toEntity(LogEntityDto dto);
    LogEntityDto toDto(LogEntity entity);
}
