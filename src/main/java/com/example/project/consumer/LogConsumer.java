package com.example.project.consumer;

import com.example.project.dto.LogEntityDto;
import com.example.project.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogConsumer {

    private final LogService logService;

    @RabbitListener(queues = "log.travel.agency.queue")
    public void handleEvent(LogEntityDto event) {
        logService.saveLog(event);
    }
}

