package com.previx.platform.extinguisher.application.imports;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ImportRowTransaction {
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void run(Runnable operation) {
        operation.run();
    }
}
