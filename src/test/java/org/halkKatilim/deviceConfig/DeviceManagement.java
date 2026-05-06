package org.halkKatilim.deviceConfig;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.halkKatilim.enums.Platform;
import org.halkKatilim.utility.terminal.Terminal;
import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

import static org.halkKatilim.deviceConfig.DeviceConfigText.*;


@Slf4j
@Component
public class DeviceManagement {

    private final EnumMap<Platform, AtomicBoolean> USED =
            new EnumMap<>(Platform.class);

    private final Path BASE_PATH = Path.of("src", "test", "resources", "deviceConfig");
    private final Map<Platform, Path> PATHS = Map.of(
            Platform.IOS, BASE_PATH.resolve("ios.json"),
            Platform.ANDROID, BASE_PATH.resolve("android.json")
    );

    private final ObjectMapper MAPPER = new ObjectMapper()
            .findAndRegisterModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final Terminal terminal;

    public DeviceManagement(Terminal terminal) {
        this.terminal = terminal;
        for (Platform p : Platform.values()) {
            USED.put(p, new AtomicBoolean(false));
        }
    }

    public void stopPlatformIfUsed(Platform platform) {
        if (isUsed(platform)) {
            log.info(STOPPING_PLATFORM, platform.name());
            terminal.runShellScript(platform.getStopScript());
        }
    }

    public void markUsed(Platform platform) {
        log.info(MARKING_PLATFORM_USED, platform);
        USED.get(platform).set(true);
    }

    public boolean isUsed(Platform platform) {
        return USED.get(platform).get();
    }

    public List<Map<String, String>> getDevices(Platform platform) {
        Path path = PATHS.get(platform);
        if (path == null) {
            log.error(NO_JSON_PATH, platform);
            return List.of();
        }
        log.info(RETRIEVING_DEVICES, platform);
        return readDevices(path);
    }

    private List<Map<String, String>> readDevices(Path path) {
        try {
            log.debug(READING_CONFIG, path);
            List<Map<String, String>> devices = MAPPER.readValue(path.toFile(), new TypeReference<>() {});
            log.debug(DEVICES_FOUND, devices.size(), path);
            return devices.stream()
                    .map(this::mergeWithDefaults)
                    .toList();
        } catch (IOException e) {
            log.error(FAILED_TO_READ_CONFIG, path, e.getMessage());
            return List.of();
        }
    }

    private Map<String, String> mergeWithDefaults(Map<String, String> device) {
        Map<String, String> merged = new LinkedHashMap<>(device);
        log.trace(MERGED_DEVICE_MAP, merged);
        return merged;
    }
}