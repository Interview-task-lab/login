package org.halkKatilim.utility.helpers;

import org.halkKatilim.enums.Platform;
import org.halkKatilim.deviceConfig.DeviceManagement;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.utility.helpers.HelperText.*;

@Slf4j
@Component
public final class DevicePoolManager {

    private final Map<Platform, Queue<Map<String, String>>> POOLS =
            new EnumMap<>(Platform.class);

    private final DeviceManagement deviceManagement;

    public DevicePoolManager(DeviceManagement deviceManagement) {
        this.deviceManagement = deviceManagement;
        Arrays.stream(Platform.values())
                .forEach(p -> POOLS.put(p, new ConcurrentLinkedQueue<>()));
    }

    public void reloadPools(Platform platform) {
        Queue<Map<String, String>> pool = POOLS.get(platform);
        pool.clear();

        List<Map<String, String>> allDevices = deviceManagement.getDevices(platform);
        if (allDevices == null || allDevices.isEmpty()) {
            log.error(NO_DEVICES_FOUND, platform);
            return;
        }

        Map<String, String> device = allDevices.getFirst();
        int fixedPort = platform == Platform.ANDROID ? 4725 : 4726;
        device.put("appium:appiumServerPort", String.valueOf(fixedPort));

        pool.add(device);
        log.info(POOL_RELOADED, platform, fixedPort, pool.size());
    }

    public Queue<Map<String, String>> getPool(Platform platform) {
        return POOLS.get(platform);
    }
}