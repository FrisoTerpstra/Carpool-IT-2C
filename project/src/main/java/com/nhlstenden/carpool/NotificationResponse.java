package com.nhlstenden.carpool;

import com.nhlstenden.carpool.domain.Notification;
import com.nhlstenden.carpool.domain.NotificationType;
import java.time.LocalDateTime;

public class NotificationResponse
{
    private final Long id;
    private final Long tripId;
    private final NotificationType type;
    private final boolean read;
    private final LocalDateTime createdAt;

    public NotificationResponse(Notification notification)
    {
        this.id = notification.getId();
        this.tripId = notification.getTrip().getId();
        this.type = notification.getType();
        this.read = notification.isRead();
        this.createdAt = notification.getCreatedAt();
    }

    public Long getId()
    {
        return this.id;
    }

    public Long getTripId()
    {
        return this.tripId;
    }

    public NotificationType getType()
    {
        return this.type;
    }

    public boolean isRead()
    {
        return this.read;
    }

    public LocalDateTime getCreatedAt()
    {
        return this.createdAt;
    }
}