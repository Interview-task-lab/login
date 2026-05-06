package org.halkKatilim.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;
    private static final int maxRetryCount = 1;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetryCount) {
            log.warn("🔄 Test failed: {}. Retrying {}/{}...", result.getName(), retryCount + 1, maxRetryCount);
            retryCount++;
            return true;
        }
        return false;
    }
}
