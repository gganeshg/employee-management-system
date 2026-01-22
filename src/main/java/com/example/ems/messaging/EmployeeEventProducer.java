package com.example.ems.messaging;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventProducer {

    @Autowired
    private JmsTemplate jmsTemplate;

    @Value("${ems.queue.employee-events}")
    private String employeeEventsQueue;

    public void send(EmployeeEvent event) {
        jmsTemplate.convertAndSend(employeeEventsQueue, event);
    }
}
