package com.achraf.creditservice.repository;

import com.achraf.creditservice.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByEventId(String eventId);
    List<Notification> findByUserSubOrderByCreatedAtDesc(String userSub);
}
