package org.halkKatilim.utility.helpers;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.appium.java_client.remote.options.BaseOptions;
import org.halkKatilim.enums.Platform;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public final class CapabilityFactory {

    public CapabilityFactory() {
    }

    @Value("${appium.ios.app.path}")
    private String iosAppPath;

    @Value("${appium.ios.bundle.id}")
    private String iosBundleId;

    @Value("${appium.android.app.path}")
    private String androidAppPath;

    @Value("${appium.android.app.package}")
    private String androidAppPackage;


    // --- Capability Flags ---
    private static final boolean APP_NO_RESET = false;
    private static final boolean FULL_RESET = false;
    private static final boolean HEADLESS = false;
    private static final String LANGUAGE = "en";
    private static final String LOCALE = "US";
    private static final boolean RECORD_VIDEO = false;
    private static final boolean AUTO_ACCEPT_ALERTS = true;
    private static final boolean AUTO_DISMISS_ALERTS = false;

    // --- Capability Keys ---
    private static final String CAP_RECORD_VIDEO = "appium:recordVideo";
    private static final String CAP_AUTO_ACCEPT_ALERTS = "appium:autoAcceptAlerts";
    private static final String CAP_AUTO_DISMISS_ALERTS = "appium:autoDismissAlerts";

    private static final long NEW_COMMAND_TIMEOUT = 30000L;

    public XCUITestOptions forIOS(Map<String, String> device) {
        String IOS_AUTOMATION_NAME = "XCUITest";
        XCUITestOptions options = new XCUITestOptions()
                .setAutomationName(IOS_AUTOMATION_NAME)
                .setApp(iosAppPath)
                .setBundleId(iosBundleId)
                .setNoReset(true)
                .setAutoAcceptAlerts(true)
                .setAutoDismissAlerts(true)
                .amend("useNewWDA", true)
                .amend("showXcodeLog", true)
                .amend("wdaLaunchTimeout", 60000)
                .amend("wdaConnectionTimeout", 60000)
                .amend("appium:waitForQuiescence", false);
        applyCommonOptions(options, Platform.IOS);
        applyDeviceCapabilities(options, device, "iPhone");

        return options;
    }

    public UiAutomator2Options forAndroid(Map<String, String> device) {
        // --- Local Platform Config ---
        String ANDROID_AUTOMATION_NAME = "UiAutomator2";
        UiAutomator2Options options = new UiAutomator2Options()
                .setAutomationName(ANDROID_AUTOMATION_NAME)
                .setApp(androidAppPath)
                .setAppPackage(androidAppPackage)
                .setNoReset(APP_NO_RESET)
                .setNewCommandTimeout(Duration.ofMillis(NEW_COMMAND_TIMEOUT))
                .setIsHeadless(HEADLESS)
                .amend("autoGrantPermissions", true)
                .amend("ignoreHiddenApiPolicyError", true)
                .amend("disableWindowAnimation", true)
                .amend("forceLocationManager", true);
        applyCommonOptions(options, Platform.ANDROID);
        applyDeviceCapabilities(options, device, "Android");
        return options;
    }

    private void applyCommonOptions(BaseOptions<?> options, Platform platform) {
        options.setPlatformName(platform == Platform.ANDROID ? "android" : "ios")
                .setFullReset(FULL_RESET)
                .amend(CAP_RECORD_VIDEO, RECORD_VIDEO)
                .amend(CAP_AUTO_ACCEPT_ALERTS, AUTO_ACCEPT_ALERTS)
                .amend(CAP_AUTO_DISMISS_ALERTS, AUTO_DISMISS_ALERTS)
                .setCapability("autoWebview", false);
        if (options instanceof XCUITestOptions iosOpts) {
            iosOpts.setLanguage(LANGUAGE).setLocale(LOCALE);
        }
    }

    private <T extends BaseOptions<T>> void applyDeviceCapabilities(T options, Map<String, String> device, String defaultName) {
        Map<String, String> safeDevice = getStringStringMap(options, device, defaultName);
        safeDevice.forEach((key, value) -> {
            boolean isAppiumCap = key.startsWith("appium:");
            if (notEmpty(value) && isAppiumCap) {
                Object parsed = value.matches("\\d+") ? Integer.parseInt(value) : value;
                options.setCapability(key, parsed);
            }
        });
    }

    private <T extends BaseOptions<T>> Map<String, String> getStringStringMap(T options, Map<String, String> device, String defaultName) {
        Map<String, String> safeDevice = device == null ? Map.of() : device;
        List<String> baseKeys = List.of(
                "appium:deviceName",
                "appium:platformVersion",
                "appium:udid"
        );
        Map<String, String> defaults = Map.of(
                "appium:deviceName", defaultName,
                "appium:platformVersion", "latest",
                "appium:udid", ""
        );
        baseKeys.forEach(k -> {
            String value = safeDevice.get(k);
            options.setCapability(k, notEmpty(value) ? value : defaults.get(k));
        });
        return safeDevice;
    }

    private boolean notEmpty(String v) {
        return v != null && !v.trim().isEmpty();
    }

    public void grantRuntimePermissions(AppiumDriver driver, String appId, Platform platform) {
        if (platform == Platform.ANDROID) {
            String udid = driver.getCapabilities().getCapability("udid").toString();
            grantAndroidPermissions(udid, appId);
            return;
        }
        if (platform == Platform.IOS) {
            grantIOSPermission(appId);
        }
    }

    public void grantIOSPermission(String bundleId) {
        try {
            grant("camera", bundleId);
            grant("microphone", bundleId);
            grant("photos", bundleId);
            grant("location", bundleId);
        } catch (Exception ignored) {
        }
    }

    private void grant(String service, String bundleId) throws Exception {
        new ProcessBuilder(
                "xcrun", "simctl", "privacy", "booted",
                "grant", service, bundleId).redirectErrorStream(true)
                .start()
                .waitFor();
    }

    public void grantAndroidPermissions(String udid, String pkg) {
        List<String> permissions = List.of(
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.ACCESS_BACKGROUND_LOCATION",
                "android.permission.CAMERA");
        permissions.forEach(perm -> runAdb(udid, "pm", "grant", pkg, perm));
        runAdb(udid, "settings", "put", "secure", "location_mode", "3"); // High Accuracy
        runAdb(udid, "appops", "set", pkg, "ACCESS_FINE_LOCATION", "allow"); // optional
        runAdb(udid, "appops", "set", pkg, "CAMERA", "allow");
    }

    private void runAdb(String udid, String... commands) {
        try {
            List<String> cmd = new ArrayList<>();
            cmd.add("adb");
            cmd.add("-s");
            cmd.add(udid);
            cmd.add("shell");
            cmd.addAll(List.of(commands));
            new ProcessBuilder(cmd)
                    .redirectErrorStream(true)
                    .start()
                    .waitFor();
        } catch (Exception ignored) {
        }
    }
}