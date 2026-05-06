package org.halkKatilim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.halkKatilim.service.TestExecutionService;

@SpringBootApplication
@EnableScheduling
@EnableAsync
public class HalkBankAutomationApplication {

    private final TestExecutionService testExecutionService;

    public HalkBankAutomationApplication(TestExecutionService testExecutionService) {
        this.testExecutionService = testExecutionService;
    }

    public static void main(String[] args) {
        SpringApplication.run(HalkBankAutomationApplication.class, args);
    }

    @Scheduled(cron = "0 1,21,41 * * * ?")
    public void scheduledRunTest() {
        testExecutionService.executeTest();
    }
}
