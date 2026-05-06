package org.halkKatilim.utility.helpers;

import org.halkKatilim.enums.Platform;

import org.halkKatilim.utility.terminal.Terminal;
import org.springframework.stereotype.Component;
import org.halkKatilim.deviceConfig.DeviceManagement;
import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.utility.helpers.HelperText.*;

@Slf4j
@Component
public final class SuiteManager {

    private final Terminal terminal;
    private final DeviceManagement deviceManagement;

    public SuiteManager(Terminal terminal, DeviceManagement deviceManagement) {
        this.terminal = terminal;
        this.deviceManagement = deviceManagement;
    }

    public void cleanupAfterSuite() {
        cleanup();
        log.info(AFTER_SUITE_CLEANUP);
    }

    private void cleanup() {
        stopDevice();
        terminal.runShellScriptWithParameter("scripts/stop-all.sh");
        log.info(CLEANUP_FINISHED);
    }

    public void createReport() {
        terminal.runShellScriptWithParameter("scripts/create-allure-report.sh");
    }

    private void stopDevice() {
        for (Platform platform : Platform.values()) {
             deviceManagement.stopPlatformIfUsed(platform);
        }
    }
}