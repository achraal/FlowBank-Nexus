package com.achraf.creditservice.web;

import com.achraf.creditservice.entities.Notification;
import com.achraf.creditservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationRepository notificationRepository;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<List<Notification>> getMyNotifications(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(notificationRepository.findByUserSubOrderByCreatedAtDesc(jwt.getSubject()));
    }

    @PatchMapping("/{id}/read")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        notificationRepository.findById(id)
                .filter(n -> n.getUserSub().equals(jwt.getSubject()))
                .ifPresent(n -> {
                    n.setRead(true);
                    notificationRepository.save(n);
                });
        return ResponseEntity.noContent().build();
    }
}
