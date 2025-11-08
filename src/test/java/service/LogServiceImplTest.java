package service;
import com.example.project.entity.LogEntity;
import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import com.example.project.event.LogEvent;
import com.example.project.mapper.LogMapper;
import com.example.project.repository.LogRepository;
import com.example.project.service.LogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LogService Unit Tests")
class LogServiceTest {

    @Mock
    private LogRepository logRepository;

    @Mock
    private LogMapper logMapper;

    @InjectMocks
    private LogServiceImpl logService;

    private LogEvent logEvent;
    private LogEntity logEntity;
    private UUID testId;
    private String testUserId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testUserId = UUID.randomUUID().toString();

        logEvent = new LogEvent(
                testId,
                EventType.LOGIN_EVENT,
                testUserId,
                ServiceType.AUTH_SERVICE,
                "User logged in successfully"
        );

        logEntity = LogEntity.builder()
                .id(testId)
                .eventType(EventType.LOGIN_EVENT)
                .userId(testUserId)
                .serviceType(ServiceType.AUTH_SERVICE)
                .details("User logged in successfully")
                .build();
    }

    @Test
    @DisplayName("Should save log successfully")
    void testSaveLog() {
        when(logMapper.toEntityFromEvent(logEvent)).thenReturn(logEntity);
        when(logRepository.save(any(LogEntity.class))).thenReturn(logEntity);

        LogEntity result = logService.saveLog(logEvent);

        assertNotNull(result);
        assertEquals(testId, result.getId());
        assertEquals(EventType.LOGIN_EVENT, result.getEventType());
        assertEquals(testUserId, result.getUserId());
        assertEquals(ServiceType.AUTH_SERVICE, result.getServiceType());

        verify(logMapper, times(1)).toEntityFromEvent(logEvent);
        verify(logRepository, times(1)).save(any(LogEntity.class));
    }

    @Test
    @DisplayName("Should get all logs")
    void testGetAllLogs() {
        LogEntity logEntity2 = LogEntity.builder()
                .id(UUID.randomUUID())
                .eventType(EventType.LOGIN_EVENT)
                .userId(UUID.randomUUID().toString())
                .serviceType(ServiceType.AUTH_SERVICE)
                .details("Another event")
                .build();

        List<LogEntity> logs = List.of(logEntity, logEntity2);
        when(logRepository.findAll()).thenReturn(logs);

        List<LogEntity> result = logService.getAllLogs();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(logRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get empty list when no logs exist")
    void testGetAllLogsEmpty() {
        when(logRepository.findAll()).thenReturn(List.of());

        List<LogEntity> result = logService.getAllLogs();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(logRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get logs by user ID")
    void testGetLogsByUser() {
        List<LogEntity> logs = List.of(logEntity);
        when(logRepository.findByUserId(testUserId)).thenReturn(logs);

        List<LogEntity> result = logService.getLogsByUser(testUserId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUserId, result.get(0).getUserId());
        verify(logRepository, times(1)).findByUserId(testUserId);
    }

    @Test
    @DisplayName("Should get empty list when no logs found for user")
    void testGetLogsByUserNotFound() {
        when(logRepository.findByUserId(testUserId)).thenReturn(List.of());

        List<LogEntity> result = logService.getLogsByUser(testUserId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(logRepository, times(1)).findByUserId(testUserId);
    }

    @Test
    @DisplayName("Should get logs by event type")
    void testGetLogsByEventType() {
        List<LogEntity> logs = List.of(logEntity);
        when(logRepository.findByEventType(EventType.LOGIN_EVENT)).thenReturn(logs);

        List<LogEntity> result = logService.getLogsByEventType(EventType.LOGIN_EVENT);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(EventType.LOGIN_EVENT, result.get(0).getEventType());
        verify(logRepository, times(1)).findByEventType(EventType.LOGIN_EVENT);
    }

    @Test
    @DisplayName("Should get logs by service type")
    void testGetLogsByService() {
        List<LogEntity> logs = List.of(logEntity);
        when(logRepository.findByServiceType(ServiceType.AUTH_SERVICE)).thenReturn(logs);

        List<LogEntity> result = logService.getLogsByService(ServiceType.AUTH_SERVICE);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ServiceType.AUTH_SERVICE, result.get(0).getServiceType());
        verify(logRepository, times(1)).findByServiceType(ServiceType.AUTH_SERVICE);
    }

    @Test
    @DisplayName("Should delete all logs")
    void testDeleteAllLogs() {
        logService.deleteAllLogs();

        verify(logRepository, times(1)).deleteAll();
    }

    @Test
    @DisplayName("Should get log by ID successfully")
    void testGetLogById() {
        when(logRepository.findById(testId)).thenReturn(Optional.of(logEntity));

        LogEntity result = logService.getLogById(testId);

        assertNotNull(result);
        assertEquals(testId, result.getId());
        verify(logRepository, times(1)).findById(testId);
    }

    @Test
    @DisplayName("Should throw RuntimeException when log not found by ID")
    void testGetLogByIdNotFound() {
        when(logRepository.findById(testId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> logService.getLogById(testId));

        assertTrue(exception.getMessage().contains("Log not found"));
        verify(logRepository, times(1)).findById(testId);
    }
}
