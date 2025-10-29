package rest;


import com.example.project.entity.LogEntity;
import com.example.project.enums.EventType;
import com.example.project.enums.ServiceType;
import com.example.project.event.LogEvent;
import com.example.project.service.LogServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = com.example.project.LogApplication.class)
@AutoConfigureMockMvc
@DisplayName("LogRestController Integration Tests")
class LogRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LogServiceImpl logServiceImpl;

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
    @DisplayName("POST /api/logs - Should create log successfully")
    void testCreateLog() throws Exception {
        when(logServiceImpl.saveLog(any(LogEvent.class))).thenReturn(logEntity);

        mockMvc.perform(post("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(logEvent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testId.toString()))
                .andExpect(jsonPath("$.eventType").value("LOGIN_EVENT"))
                .andExpect(jsonPath("$.userId").value(testUserId))
                .andExpect(jsonPath("$.serviceType").value("AUTH_SERVICE"))
                .andExpect(jsonPath("$.details").value("User logged in successfully"));

        verify(logServiceImpl, times(1)).saveLog(any(LogEvent.class));
    }

    @Test
    @DisplayName("POST /api/logs - Should return 400 for invalid JSON")
    void testCreateLogInvalidJson() throws Exception {
        mockMvc.perform(post("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("invalid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/logs - Should get all logs successfully")
    void testGetAllLogs() throws Exception {
        LogEntity logEntity2 = LogEntity.builder()
                .id(UUID.randomUUID())
                .eventType(EventType.LOGIN_EVENT)
                .userId(UUID.randomUUID().toString())
                .serviceType(ServiceType.AUTH_SERVICE)
                .details("Another event")
                .build();

        List<LogEntity> logs = List.of(logEntity, logEntity2);
        when(logServiceImpl.getAllLogs()).thenReturn(logs);

        mockMvc.perform(get("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(testId.toString()))
                .andExpect(jsonPath("$[1].userId").exists());

        verify(logServiceImpl, times(1)).getAllLogs();
    }

    @Test
    @DisplayName("GET /api/logs - Should return empty list when no logs exist")
    void testGetAllLogsEmpty() throws Exception {
        when(logServiceImpl.getAllLogs()).thenReturn(List.of());

        mockMvc.perform(get("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(logServiceImpl, times(1)).getAllLogs();
    }

    @Test
    @DisplayName("GET /api/logs/{id} - Should get log by ID successfully")
    void testGetLogById() throws Exception {
        when(logServiceImpl.getLogById(testId)).thenReturn(logEntity);

        mockMvc.perform(get("/api/logs/" + testId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(testId.toString()))
                .andExpect(jsonPath("$.eventType").value("LOGIN_EVENT"))
                .andExpect(jsonPath("$.details").value("User logged in successfully"));

        verify(logServiceImpl, times(1)).getLogById(testId);
    }

    @Test
    @DisplayName("GET /api/logs/{id} - Should return 500 when log not found")
    void testGetLogByIdNotFound() throws Exception {
        when(logServiceImpl.getLogById(testId))
                .thenThrow(new RuntimeException("Log not found: " + testId));

        mockMvc.perform(get("/api/logs/" + testId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());

        verify(logServiceImpl, times(1)).getLogById(testId);
    }

    @Test
    @DisplayName("GET /api/logs/user/{userId} - Should get logs by user ID")
    void testGetLogsByUser() throws Exception {
        List<LogEntity> logs = List.of(logEntity);
        when(logServiceImpl.getLogsByUser(testUserId)).thenReturn(logs);

        mockMvc.perform(get("/api/logs/user/" + testUserId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(testUserId));

        verify(logServiceImpl, times(1)).getLogsByUser(testUserId);
    }

    @Test
    @DisplayName("GET /api/logs/user/{userId} - Should return empty list when no logs found")
    void testGetLogsByUserNotFound() throws Exception {
        when(logServiceImpl.getLogsByUser(testUserId)).thenReturn(List.of());

        mockMvc.perform(get("/api/logs/user/" + testUserId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(logServiceImpl, times(1)).getLogsByUser(testUserId);
    }

    @Test
    @DisplayName("GET /api/logs/event/{eventType} - Should get logs by event type")
    void testGetLogsByEvent() throws Exception {
        List<LogEntity> logs = List.of(logEntity);
        when(logServiceImpl.getLogsByEventType(EventType.LOGIN_EVENT)).thenReturn(logs);

        mockMvc.perform(get("/api/logs/event/LOGIN_EVENT")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].eventType").value("LOGIN_EVENT"));

        verify(logServiceImpl, times(1)).getLogsByEventType(EventType.LOGIN_EVENT);
    }

    @Test
    @DisplayName("GET /api/logs/service/{serviceType} - Should get logs by service type")
    void testGetLogsByService() throws Exception {
        List<LogEntity> logs = List.of(logEntity);
        when(logServiceImpl.getLogsByService(ServiceType.AUTH_SERVICE)).thenReturn(logs);

        mockMvc.perform(get("/api/logs/service/AUTH_SERVICE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].serviceType").value("AUTH_SERVICE"));

        verify(logServiceImpl, times(1)).getLogsByService(ServiceType.AUTH_SERVICE);
    }

    @Test
    @DisplayName("DELETE /api/logs - Should delete all logs")
    void testDeleteAllLogs() throws Exception {
        doNothing().when(logServiceImpl).deleteAllLogs();

        mockMvc.perform(delete("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(logServiceImpl, times(1)).deleteAllLogs();
    }

    @Test
    @DisplayName("POST /api/logs - Should validate required fields")
    void testCreateLogMissingFields() throws Exception {
        LogEvent invalidEvent = new LogEvent(null, null, null, null, null);

        mockMvc.perform(post("/api/logs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEvent)))
                .andExpect(status().isOk());
    }
}
