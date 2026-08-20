package com.it213.ss7.bt4;

/** Dữ liệu khiếu nại đã được chuẩn hoá từ tin nhắn tự do của khách hàng. */
public record ComplaintExtraction(
        String orderCode,
        String issueType,
        int delayHours,
        String customerDemand,
        boolean requiresUrgentEscalation
) {}
