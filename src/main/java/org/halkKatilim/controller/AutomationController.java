package org.halkKatilim.controller;

import org.halkKatilim.service.TestExecutionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/run-tests")
public class AutomationController {

    private final TestExecutionService testExecutionService;

    public AutomationController(TestExecutionService testExecutionService) {
        this.testExecutionService = testExecutionService;
    }

    @PostMapping()
    public ResponseEntity<Map<String, String>> runTest() {
        Map<String, String> response = new HashMap<>();

        if (testExecutionService.isTestRunning()) {
            response.put("status", "CONFLICT");
            response.put("message", "A test execution is already in progress. Please wait until it completes.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        testExecutionService.executeTest();

        response.put("status", "ACCEPTED");
        response.put("message", "Test execution started in the background.");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
