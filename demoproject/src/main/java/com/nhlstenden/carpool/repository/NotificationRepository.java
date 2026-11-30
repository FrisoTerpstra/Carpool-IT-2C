package com.nhlstenden.carpool.repository;

import com.nhlstenden.carpool.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {
}
