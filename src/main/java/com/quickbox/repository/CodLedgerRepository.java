package com.quickbox.repository;

import com.quickbox.model.CodLedger;
import com.quickbox.model.CodStatus;
import com.quickbox.model.Order;
import com.quickbox.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CodLedgerRepository extends JpaRepository<CodLedger, Long> {
    List<CodLedger> findByClient(User client);
    List<CodLedger> findByRider(User rider);
    List<CodLedger> findByOrder(Order order);
    List<CodLedger> findByStatus(CodStatus status);
    List<CodLedger> findByClientAndCreatedAtBetween(User client, LocalDateTime from, LocalDateTime to);
    List<CodLedger> findByRiderAndCreatedAtBetween(User rider, LocalDateTime from, LocalDateTime to);
}


