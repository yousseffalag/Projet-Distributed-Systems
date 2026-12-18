package com.falag.youssef.auditservice.controllers;

import com.falag.youssef.auditservice.dto.CreditAuditResponse;
import com.falag.youssef.auditservice.repositories.CreditAuditRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/advisor/audit")
public class CreditAuditController {
    private final CreditAuditRepository auditRepository;

    public CreditAuditController(CreditAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @GetMapping("/{reference}")
    @PreAuthorize("hasRole('ADVISOR')")
    public List<CreditAuditResponse> byCreditReference(@PathVariable String reference) {
        return auditRepository.findAllByReferenceOrderByOccurredAtAsc(reference).stream()
                .map(CreditAuditResponse::from)
                .toList();
    }
}
