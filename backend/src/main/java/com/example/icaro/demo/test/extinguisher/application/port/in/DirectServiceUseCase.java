package com.example.icaro.demo.test.extinguisher.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface DirectServiceUseCase {
    Receipt register(Command command);

    record Command(UUID requestId, long equipmentId, String activityType, LocalDate completedAt,
                   String outcome, String result, LocalDate nextDate) {}
    record Receipt(long orderId, long itemId) {}
}
