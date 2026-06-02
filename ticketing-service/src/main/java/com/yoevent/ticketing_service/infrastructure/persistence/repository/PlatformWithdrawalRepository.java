package com.yoevent.ticketing_service.infrastructure.persistence.repository;

import com.yoevent.ticketing_service.infrastructure.persistence.entity.PlatformWithdrawal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;

@Repository
public interface PlatformWithdrawalRepository extends JpaRepository<PlatformWithdrawal, UUID> {

    @Query(value = "SELECT COALESCE(SUM(amount), 0) FROM platform_withdrawal", nativeQuery = true)
    BigDecimal sumWithdrawals();
}
