package com.example.project.rest;

import com.example.project.entity.LogEntity;
import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import com.example.project.event.LogEvent;
import com.example.project.service.LogServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/logs")
public class LogRestController {

    private final LogServiceImpl logServiceImpl;

    @PostMapping
    public ResponseEntity<LogEntity> createLog(@RequestBody LogEvent dto) {
        return ResponseEntity.ok(logServiceImpl.saveLog(dto));
    }

    @GetMapping
    public List<LogEntity> getAllLogs() {
        return logServiceImpl.getAllLogs();
    }

    @GetMapping("/{id}")
    public LogEntity getLogById(@PathVariable UUID id) {
        return logServiceImpl.getLogById(id);
    }

    @GetMapping("/user/{userId}")
    public List<LogEntity> getLogsByUser(@PathVariable String userId) {
        return logServiceImpl.getLogsByUser(userId);
    }

    @GetMapping("/event/{eventType}")
    public List<LogEntity> getLogsByEvent(@PathVariable EventType eventType) {
        return logServiceImpl.getLogsByEventType(eventType);
    }

    @GetMapping("/service/{serviceType}")
    public List<LogEntity> getLogsByService(@PathVariable ServiceType serviceType) {
        return logServiceImpl.getLogsByService(serviceType);
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllLogs() {
        logServiceImpl.deleteAllLogs();
        return ResponseEntity.noContent().build();
    }
}
