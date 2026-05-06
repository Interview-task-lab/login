package org.halkKatilim.enums;

import lombok.Getter;

@Getter
public enum Language {
    TURKISH("Türkçe"),
    ENGLISH("English");

    private final String display;

    Language(String display) {
        this.display = display;
    }

}