package com.sabya.atm.infrastructure.persistence.repositories;

import com.sabya.atm.infrastructure.persistence.entities.SessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface SessionJpaRepository extends JpaRepository<SessionEntity, String> {

    Optional<SessionEntity> findByCardNumberAndIsActive(String cardNumber, Boolean isActive);

    @Modifying
    @Query("DELETE FROM SessionEntity s WHERE s.isActive = false AND s.expiryTime < :now")
    void deleteByIsActiveFalseAndExpiryTimeBefore(@Param("now") LocalDateTime now);
}
