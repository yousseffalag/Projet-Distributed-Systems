package com.falag.youssef.creditservice.repositories;

import com.falag.youssef.creditservice.entities.CreditEventOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditEventOutboxRepository extends JpaRepository<CreditEventOutbox, String> {
    List<CreditEventOutbox> findTop100ByDeliveredAtIsNullOrderByCreatedAtAsc();
}
