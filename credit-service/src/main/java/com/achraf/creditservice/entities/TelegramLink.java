package com.achraf.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "telegram_link")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TelegramLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_sub", nullable = false, unique = true, length = 100)
    private String userSub;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "telegram_chat_id", unique = true)
    private Long telegramChatId;

    @Column(name = "linking_code", unique = true, length = 20)
    private String linkingCode;

    @Column(name = "code_expires_at")
    private LocalDateTime codeExpiresAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
}
