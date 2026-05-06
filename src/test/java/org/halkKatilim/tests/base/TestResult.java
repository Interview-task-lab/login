package org.halkKatilim.tests.base;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class TestResult {
    private final AtomicInteger passed = new AtomicInteger(0);
    private final AtomicInteger failed = new AtomicInteger(0);
    private final AtomicInteger skipped = new AtomicInteger(0);

    public void incrementPassed() {
        passed.incrementAndGet();
    }

    public void incrementFailed() {
        failed.incrementAndGet();
    }

    public void incrementSkipped() {
        skipped.incrementAndGet();
    }

    public int getPassedCount() {
        return passed.get();
    }

    public int getTotalCount() {
        return passed.get() + failed.get() + skipped.get();
    }

    public double getSuccessRate() {
        int total = getTotalCount();
        if (total == 0) return 0.0;
        return (double) getPassedCount() / total * 100;
    }
}
