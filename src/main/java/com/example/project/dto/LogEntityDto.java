package com.example.project.dto;


import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEntityDto {
    private UUID id;

    @NotNull
    @NotBlank(message = "Event type cannot be null or blank")
    private EventType eventType;

    @NotNull
    @NotBlank(message = "User ID cannot be null or blank")
    private String userId;

    @NotNull
    @NotBlank(message = "Service type cannot be null or blank")
    private ServiceType serviceType;
    private String details;



}
