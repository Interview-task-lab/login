package org.halkKatilim.utility.helpers;

final class HelperText {
    // AppUtils
    static final String DRIVER_NULL = "Driver is null, cannot check app installation";
    static final String APP_LIFECYCLE_FAILED = "App lifecycle failed: {}";
    static final String INSTALLED_APP = "Installed app -> {}";
    static final String LAUNCHED_APP = "Launched app -> {}";
    static final String APP_NOT_READY = "App may not be fully ready -> {}";

    // DeviceManager
    static final String DEVICE_OR_PLATFORM_NULL = "device or platform cannot be null";
    static final String PREPARING_ENVIRONMENT = "Preparing environment for device='{}' on platform='{}'...";

    // DevicePoolManager
    static final String NO_DEVICES_FOUND = "No devices found for platform: {}";
    static final String POOL_RELOADED = "Device pool reloaded for {} (Fixed Port={}) -> Pool Size={}";

    // SuiteManager
    static final String AFTER_SUITE_CLEANUP = "AfterSuite cleanup completed.";
    static final String CLEANUP_FINISHED = "Cleanup finished.";
}
