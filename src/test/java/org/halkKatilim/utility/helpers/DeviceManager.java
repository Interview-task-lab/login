package org.halkKatilim.utility.helpers;
import org.halkKatilim.enums.Platform;

import org.halkKatilim.driver.Driver;
import org.springframework.stereotype.Component;
import org.halkKatilim.utility.terminal.Terminal;

import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.utility.helpers.HelperText.*;

@Slf4j
@Component
public final class DeviceManager {

    private final Driver driver;
    private final DevicePoolManager devicePoolManager;
    private final Terminal terminal;

    public DeviceManager(Driver driver, DevicePoolManager devicePoolManager, Terminal terminal) {
        this.driver = driver;
        this.devicePoolManager = devicePoolManager;
        this.terminal = terminal;
    }

    public void prepare(String device, String platform) {

        if (device == null || platform == null) {
            throw new IllegalArgumentException(DEVICE_OR_PLATFORM_NULL);
        }

        Platform resolvedPlatform =
                "android".equalsIgnoreCase(platform)
                        ? Platform.ANDROID
                        : Platform.IOS;

        driver.setPlatformForThread(resolvedPlatform);

        log.info(PREPARING_ENVIRONMENT, device, platform);

        startDevice(device, platform);
        devicePoolManager.reloadPools(resolvedPlatform);
    }

    private void startDevice(String device, String platform) {

        String platformParam =
                "android".equalsIgnoreCase(platform) ? "true" : "false";

        String script = "scripts/start-all.sh";
        terminal.runShellScriptWithParameter(
                script,
                platformParam, device);
    }
}