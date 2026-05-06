package org.halkKatilim.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.halkKatilim.enums.Platform;
import org.halkKatilim.utility.helpers.CapabilityFactory;
import org.halkKatilim.utility.helpers.DevicePoolManager;
import org.halkKatilim.deviceConfig.DeviceManagement;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

import static org.halkKatilim.driver.DriverText.*;

@Slf4j
@Component
public final class Driver {

    public static final int DEFAULT_WAIT = 15;
    public static final String LOCAL_HUB_URL = "http://127.0.0.1";

    private final ThreadLocal<AppiumDriver> activeDriver = new ThreadLocal<>();
    private final ThreadLocal<Map<String, String>> assignedDevice = new ThreadLocal<>();
    private final ThreadLocal<Platform> activePlatform = new ThreadLocal<>();

    private final CapabilityFactory capabilityFactory;
    private final DevicePoolManager devicePoolManager;
    private final DeviceManagement deviceManagement;

    public Driver(CapabilityFactory capabilityFactory, DevicePoolManager devicePoolManager, DeviceManagement deviceManagement) {
        this.capabilityFactory = capabilityFactory;
        this.devicePoolManager = devicePoolManager;
        this.deviceManagement = deviceManagement;
    }

    /* =========================
       PLATFORM
       ========================= */

    public void setPlatformForThread(Platform platform) {
        activePlatform.set(platform);
        if (platform != null) {
            deviceManagement.markUsed(platform);
        }
    }

    public Platform getPlatformForThread() {
        return activePlatform.get();
    }

    /* =========================
       DRIVER LIFECYCLE
       ========================= */

    public void setUpByConfig() {
        try {
            if (activePlatform.get() == null) {
                throw new IllegalStateException(PLATFORM_NOT_SET);
            }

            activeDriver.set(createDriver());
            activeDriver.get().manage()
                    .timeouts()
                    .implicitlyWait(Duration.ofSeconds(DEFAULT_WAIT));
            logAssignedDevice();
        } catch (Exception e) {
            throw new RuntimeException(DRIVER_SETUP_FAILED, e);
        }
    }

    public AppiumDriver getDriver() {
        return activeDriver.get();
    }

    public void quitDriver() {
        try {
            AppiumDriver driver = activeDriver.get();
            if (driver != null && driver.getSessionId() != null) {
                driver.quit();
                log.info(DRIVER_QUIT_SUCCESS);
            }
        } catch (Exception e) {
            log.warn(DRIVER_QUIT_WARNING, e.getMessage());
        } finally {
            releaseDeviceBackToPool();
            clearContext();
        }
    }

    /* =========================
       INTERNALS
       ========================= */

    private AppiumDriver createDriver() {
        assignedDevice.set(pickDevice(activePlatform.get()));

        URL url = resolveServerUrl();

        log.info(STARTING_SESSION, activePlatform.get());

        return (activePlatform.get() == Platform.ANDROID)
                ? new AndroidDriver(url, capabilityFactory.forAndroid(assignedDevice.get()))
                : new IOSDriver(url, capabilityFactory.forIOS(assignedDevice.get()));
    }

    private URL resolveServerUrl() {
        try {
            String portStr = assignedDevice.get().get("appium:appiumServerPort");
            int port = portStr != null ? Integer.parseInt(portStr) : 4725;
            String url = String.format("%s:%d/wd/hub", LOCAL_HUB_URL, port);

            log.info(CONNECTING_TO_APPIUM, url);
            return URI.create(url).toURL();

        } catch (Exception e) {
            throw new RuntimeException(URL_RESOLUTION_FAILED, e);
        }
    }

    private Map<String, String> pickDevice(Platform platform) {
        Queue<Map<String, String>> pool = Optional
                .ofNullable(devicePoolManager.getPool(platform))
                .filter(p -> !p.isEmpty())
                .orElseThrow(() ->
                        new IllegalStateException(String.format(NO_DEVICES_IN_POOL, platform)));

        return Optional.ofNullable(pool.poll())
                .orElseThrow(() ->
                        new IllegalStateException(String.format(NO_AVAILABLE_DEVICES, platform)));
    }

    private void releaseDeviceBackToPool() {
        if (assignedDevice.get() == null) return;
        if (activePlatform.get() == null) return;

        Queue<Map<String, String>> pool = devicePoolManager.getPool(activePlatform.get());
        pool.offer(assignedDevice.get());
    }

    private void clearContext() {
        activeDriver.remove();
        assignedDevice.remove();
        activePlatform.remove();
    }

    public void logAssignedDevice() {
        Map<String, String> device = assignedDevice.get();
        if (device == null) return;
        log.info(ASSIGNED_DEVICE_INFO,
                device.get("appium:deviceName"),
                device.get("appium:udid")
        );
    }
}