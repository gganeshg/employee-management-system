package com.example.ems.notification;

import com.example.ems.messaging.EmployeeEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class SlackNotificationService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${ems.notifications.enabled:true}")
    private boolean notificationsEnabled;

    @Value("${ems.notifications.slack.webhook-url}")
    private String webhookUrl;

    @Value("${ems.notifications.slack.username:EMS Bot}")
    private String username;

    @Value("${ems.notifications.slack.icon-emoji::busts_in_silhouette:}")
    private String iconEmoji;

    public void sendEmployeeAdded(EmployeeEvent event) {
        send(buildText("✅ Employee ADDED", event));
    }

    public void sendEmployeeDeleted(EmployeeEvent event) {
        send(buildText("🗑️ Employee DELETED", event));
    }

    private void send(String text) {
        if (!notificationsEnabled) {
            System.out.println("Slack notifications disabled. Skipping send.");
            return;
        }
        if (webhookUrl == null || webhookUrl.isBlank() || webhookUrl.contains("REPLACE/ME")) {
            System.out.println("Slack webhook-url not configured. Skipping send.");
            return;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> payload = new HashMap<>();
            payload.put("text", text);
            payload.put("username", username);
            payload.put("icon_emoji", iconEmoji);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                System.err.println("Slack webhook returned non-2xx: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.err.println("Failed to send Slack alert: " + e.getMessage());
        }
    }

    private String buildText(String title, EmployeeEvent event) {
        return title + "\n" +
               "*Employee ID:* " + event.getEmployeeId() + "\n" +
               "*Employee Email:* " + event.getEmployeeEmail() + "\n" +
               "*Timestamp:* " + event.getTimestamp();
    }
}
