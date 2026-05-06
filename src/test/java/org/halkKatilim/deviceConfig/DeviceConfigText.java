package org.halkKatilim.deviceConfig;

final class DeviceConfigText {
    
    static final String SETTING_DEVICE_SPEC = "Setting device spec: platform={}, device={}";
    static final String SETTING_LANGUAGE = "Setting language to: {}";
    static final String CLEARING_CONTEXT = "Clearing device context for current thread";
    static final String STOPPING_PLATFORM = "Stopping platform: {}";
    static final String MARKING_PLATFORM_USED = "Marking platform as used: {}";
    static final String NO_JSON_PATH = "No JSON path found for platform: {}";
    static final String RETRIEVING_DEVICES = "Retrieving device list for platform: {}";
    static final String READING_CONFIG = "Reading device config: {}";
    static final String DEVICES_FOUND = "Found {} devices in {}";
    static final String FAILED_TO_READ_CONFIG = "Failed to read device file: {} | Error: {}";
    static final String DEVICE_SPEC_NULL = "DeviceSpec must not be null";
    static final String CONTEXT_NOT_INITIALIZED = "DeviceContext is not initialized. Did you forget to call DeviceContext.set(...) ?";
    static final String LANGUAGE_NULL = "Language must not be null";
    static final String MERGED_DEVICE_MAP = "[DeviceConfig] Final merged device map: {}";
}
