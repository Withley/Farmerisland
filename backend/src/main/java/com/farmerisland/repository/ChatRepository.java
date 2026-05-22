package com.farmerisland.repository;

import com.farmerisland.domain.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    Optional<Chat> findByConsumerIdAndFarmerId(Long consumerId, Long farmerId);

    @Query("SELECT c FROM Chat c WHERE c.consumer.id = :userId OR c.farmer.user.id = :userId ORDER BY COALESCE(c.lastMessageAt, c.createdAt) DESC")
    List<Chat> findByParticipant(@Param("userId") Long userId);
}
