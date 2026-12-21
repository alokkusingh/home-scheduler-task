package com.alok.home.scheduler.audit;

public record AuditEventRequest(
        String actor,
        String category,
        String source,
        String action,
        String httpMethod,
        String requestPath,
        String outcome,
        Integer statusCode
) {
}