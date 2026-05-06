package org.halkKatilim.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class TestExecutionService {

    private final EmailService emailService;
    private final AtomicBoolean isTestRunning = new AtomicBoolean(false);

    @Value("${automation.test.script.path}")
    private String testScriptPath;

    @Value("${automation.report.path}")
    private String reportPath;

    public TestExecutionService(EmailService emailService) {
        this.emailService = emailService;
    }

    public boolean isTestRunning() {
        return isTestRunning.get();
    }

    @Async
    public void executeTest() {
        if (!isTestRunning.compareAndSet(false, true)) {
            log.warn("A test is already running. Skipping this execution request.");
            return;
        }

        log.info("Starting automated test execution using script: {}", testScriptPath);
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("bash", testScriptPath);
            processBuilder.inheritIO();
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            log.info("Test execution completed with exit code: {}", exitCode);
            log.info("Attempting to send test report email...");
            emailService.sendTestReport(reportPath);

            if (exitCode == 0) {
                log.info("Test execution was successful.");
            } else {
                log.error("Test execution failed. Check the logs for details.");
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error occurred while running the automation script", e);
            Thread.currentThread().interrupt();
        } finally {
            isTestRunning.set(false);
            log.info("Test execution lock released.");
        }
    }
}
