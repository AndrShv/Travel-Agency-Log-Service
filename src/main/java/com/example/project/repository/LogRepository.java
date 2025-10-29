package com.example.project.repository;

import com.example.project.entity.LogEntity;
import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import com.example.project.event.LogEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LogRepository extends JpaRepository<LogEntity, UUID> {
    List<LogEntity> findByUserId(String userId);
    List<LogEntity> findByEventType(EventType type);
    List<LogEntity> findByServiceType(ServiceType serviceType);
}
