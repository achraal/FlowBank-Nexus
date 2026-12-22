package com.achraf.creditservice.repository;

import com.achraf.creditservice.entities.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramLinkRepository extends JpaRepository<TelegramLink, Long> {
    Optional<TelegramLink> findByUserSub(String userSub);
    Optional<TelegramLink> findByLinkingCode(String linkingCode);
    Optional<TelegramLink> findByTelegramChatId(Long telegramChatId);
}
