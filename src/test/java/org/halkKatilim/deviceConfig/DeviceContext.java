package org.halkKatilim.deviceConfig;

import lombok.extern.slf4j.Slf4j;
import org.halkKatilim.enums.Language;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static org.halkKatilim.deviceConfig.DeviceConfigText.*;

@Slf4j
@Component
public final class DeviceContext {

    private final ThreadLocal<DeviceSpec> device = new ThreadLocal<>();
    private final ThreadLocal<Language> language = new ThreadLocal<>();

    public void set(DeviceSpec deviceSpec) {
        Objects.requireNonNull(deviceSpec, DEVICE_SPEC_NULL);
        log.info(SETTING_DEVICE_SPEC, deviceSpec.platform(), deviceSpec.device());
        this.device.set(deviceSpec);
    }

    public DeviceSpec get() {
        DeviceSpec spec = this.device.get();
        if (spec == null) {
            throw new IllegalStateException(CONTEXT_NOT_INITIALIZED);
        }
        return spec;
    }

    public void setLanguage(Language lang) {
        Objects.requireNonNull(lang, LANGUAGE_NULL);
        log.info(SETTING_LANGUAGE, lang);
        this.language.set(lang);
    }

    public void clear() {
        log.info(CLEARING_CONTEXT);
        this.device.remove();
        this.language.remove();
    }
}