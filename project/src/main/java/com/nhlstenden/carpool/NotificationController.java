package com.nhlstenden.carpool;

import com.nhlstenden.carpool.domain.Notification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class NotificationController
{
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService)
    {
        this.notificationService = notificationService;
    }

    @GetMapping("api/notifications")
    public List<NotificationResponse> getMyNotifications()
    {
        List<Notification> notifications = this.notificationService.getMyNotifications();

        List<NotificationResponse> responses = new ArrayList<>();

        for (Notification notification : notifications)
        {
            responses.add(new NotificationResponse(notification));
        }

        return responses;
    }

    @PostMapping("/api/notifications/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(@PathVariable("id") Long id)
    {
        this.notificationService.markAsRead(id);
    }
}
