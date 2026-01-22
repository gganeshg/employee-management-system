package com.example.ems.messaging;

import com.example.ems.notification.SlackNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class EmployeeEventConsumer {

    @Autowired
    private SlackNotificationService slackNotificationService;

    @JmsListener(destination = "${ems.queue.employee-events}")
    public void consume(EmployeeEvent event) {
        if (event == null || event.getEventType() == null) {
            return;
        }

        switch (event.getEventType()) {
            case EMPLOYEE_ADDED -> slackNotificationService.sendEmployeeAdded(event);
            case EMPLOYEE_DELETED -> slackNotificationService.sendEmployeeDeleted(event);
        }
    }
}
