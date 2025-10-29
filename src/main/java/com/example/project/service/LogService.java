package com.example.project.service;


import com.example.project.dto.LogEntityDto;
import com.example.project.entity.LogEntity;
import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import com.example.project.mapper.LogMapper;
import com.example.project.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogService {

    private final LogRepository logRepository;
    private final LogMapper logMapper;

    public LogEntity saveLog(LogEntityDto dto) {
        log.info("📥 Получено событие: {} от сервиса {}", dto.getEventType(), dto.getServiceType());

        LogEntity entity = logMapper.toEntity(dto);
        LogEntity saved = logRepository.save(entity);
        log.info("✅ Лог сохранён: ID={}, Type={}, User={}", saved.getId(), saved.getEventType(), saved.getUserId());
        return saved;
    }

    public List<LogEntity> getAllLogs() {
        log.info("📄 Получение всех логов");
        return logRepository.findAll();
    }

    public List<LogEntity> getLogsByUser(String userId) {
        log.info("🔍 Получение логов по пользователю: {}", userId);
        return logRepository.findByUserId(userId);
    }

    public List<LogEntity> getLogsByEventType(EventType type) {
        log.info("🔍 Получение логов по типу события: {}", type);
        return logRepository.findByEventType(type);
    }

    public List<LogEntity> getLogsByService(ServiceType serviceType) {
        log.info("🔍 Получение логов по сервису: {}", serviceType);
        return logRepository.findByServiceType(serviceType);
    }

    public void deleteAllLogs() {
        log.warn("⚠️ Удаление всех логов!");
        logRepository.deleteAll();
    }

    public LogEntity getLogById(UUID id) {
        return logRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Log not found: " + id));
    }
}
