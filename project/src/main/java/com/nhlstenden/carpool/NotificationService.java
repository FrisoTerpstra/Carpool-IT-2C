package com.nhlstenden.carpool;

import com.nhlstenden.carpool.domain.Notification;
import com.nhlstenden.carpool.domain.NotificationType;
import com.nhlstenden.carpool.domain.Trip;
import com.nhlstenden.carpool.repository.NotificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService
{
    private final NotificationRepository notificationRepository;
    private final CarpoolUserService carpoolUserService;

    public NotificationService(NotificationRepository notificationRepository, CarpoolUserService carpoolUserService)
    {
        this.notificationRepository = notificationRepository;
        this.carpoolUserService = carpoolUserService;
    }

    @Transactional
    public Notification createNotification(CarpoolUser recipient, Trip trip, NotificationType type)
    {
        Notification notification = new Notification(recipient, trip, type);
        return this.notificationRepository.save(notification);
    }

    @Transactional
    public List<Notification> getMyNotifications()
    {
        CarpoolUser user = this.carpoolUserService.getCurrentUser();

        return this.notificationRepository.findByUser_IdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public void markAsRead(Long notificationId)
    {
        CarpoolUser user = this.carpoolUserService.getCurrentUser();

        Optional<Notification> result = this.notificationRepository
                .findByIdAndUser_Id(notificationId, user.getId());

        if (result.isEmpty())
        {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Notification not found");
        }

        Notification notification = result.get();
        notification.markAsRead();

        this.notificationRepository.save(notification);
    }


}
