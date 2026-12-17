package com.falag.youssef.creditservice.dto;

public record CreditDashboard(
        long pending,
        long accepted,
        long rejected,
        double averageDecisionTimeSeconds) {
}
