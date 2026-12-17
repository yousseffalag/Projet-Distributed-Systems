package com.falag.youssef.creditservice.repositories;

import com.falag.youssef.creditservice.entities.CreditRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, Long> {
    List<CreditRequest> findAllByClientSubjectOrderByCreatedAtDesc(String clientSubject);

    Optional<CreditRequest> findByReference(String reference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select request from CreditRequest request where request.reference = :reference")
    Optional<CreditRequest> findByReferenceForUpdate(@Param("reference") String reference);

    Optional<CreditRequest> findByClientSubjectAndIdempotencyKey(String clientSubject, String idempotencyKey);
}
