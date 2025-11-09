package com.example.project.consumer;

import com.example.project.event.LogEvent;
import com.example.project.service.LogServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogConsumer {

    private final LogServiceImpl logServiceImpl;

    @RabbitListener(queues = "log.travel.agency.queue")
    public void handleEvent(LogEvent event) {
        System.out.println("Received log event: " + event);
        System.out.println("Event ID: " + event.getId());
        System.out.println("Event Type: " + event.getEventType());
        System.out.println("User ID: " + event.getUserId());
        System.out.println("Service Type: " + event.getServiceType());
        System.out.println("Details: " + event.getDetails());

        logServiceImpl.saveLog(event);
    }
}