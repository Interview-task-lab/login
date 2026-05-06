package org.halkKatilim.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Platform {

    ANDROID("scripts/stop-emulator.sh"),
    IOS("scripts/stop-simulator.sh");

    private final String stopScript;
}
