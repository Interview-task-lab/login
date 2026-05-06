package org.halkKatilim.utility.helpers;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.InteractsWithApps;
import io.appium.java_client.appmanagement.ApplicationState;
import org.halkKatilim.enums.Platform;
import org.halkKatilim.driver.Driver;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.utility.helpers.HelperText.*;

@Slf4j
@Component
public final class AppUtils {

    private final Driver driver;
    private final CapabilityFactory capabilityFactory;

    public AppUtils(Driver driver, CapabilityFactory capabilityFactory) {
        this.driver = driver;
        this.capabilityFactory = capabilityFactory;
    }

    @Value("${appium.ios.app.path}")
    private String iosAppPath;

    @Value("${appium.ios.bundle.id}")
    private String iosBundleId;

    @Value("${appium.android.app.path}")
    private String androidAppPath;

    @Value("${appium.android.app.package}")
    private String androidAppPackage;


    public String getCurrentAppId() {
        return driver.getPlatformForThread() == Platform.ANDROID
                ? androidAppPackage
                : iosBundleId;
    }

    public String getCurrentAppPath() {
        return driver.getPlatformForThread() == Platform.ANDROID
                ? androidAppPath
                : iosAppPath;
    }

    public void ensureAppInstalled(AppiumDriver driver) {
        if (driver == null) {
            log.error(DRIVER_NULL);
            return;
        }

        try {
            InteractsWithApps apps = (InteractsWithApps) driver;
            String appId = getCurrentAppId();
            String appPath = getCurrentAppPath();

            handleDevice(apps, driver, appId, appPath);
            waitForAppReady(apps, appId);

        } catch (Exception e) {
            log.error(APP_LIFECYCLE_FAILED, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void handleDevice(InteractsWithApps apps, AppiumDriver driver,
                                         String appId, String appPath) {

        if (!apps.isAppInstalled(appId)) {
            apps.installApp(appPath);
            log.info(INSTALLED_APP, appPath);

        }

        if (apps.queryAppState(appId) != ApplicationState.RUNNING_IN_FOREGROUND) {
            launchApp(apps, driver, appId);
            log.info(LAUNCHED_APP, appId);
        } else {
            log.info("App already running in foreground -> {}", appId);
        }
    }

    private void launchApp(InteractsWithApps apps, AppiumDriver driver, String appId) {
        capabilityFactory.grantRuntimePermissions(driver, appId, this.driver.getPlatformForThread());
        apps.activateApp(appId);
    }

    private void waitForAppReady(InteractsWithApps apps, String appId) {
        long timeout = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < timeout) {
            try {
                if (apps.queryAppState(appId).toString().contains("RUNNING")) {
                    return;
                }
            } catch (Exception ignored) {}
        }

        log.warn(APP_NOT_READY, appId);
    }
}