package com.example.icaro.demo.test.extinguisher.application.port.out;

import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase.Command;
import com.example.icaro.demo.test.extinguisher.application.port.in.DirectServiceUseCase.Receipt;
import java.util.Optional;
import java.util.UUID;

public interface DirectServiceStore {
    record Key(long customerId, String actor, UUID requestId) {}
    record Registration(Command command, Receipt receipt) {}

    Optional<Registration> find(Key key);
    void save(Key key, long itemId);
}
