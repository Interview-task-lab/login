package org.halkKatilim.selector;

import org.halkKatilim.constant.SelectorType;

import org.springframework.stereotype.Component;

@Component
public class SelectorFactory {

    public SelectorFactory() {}

    public Selector createElementHelper(SelectorType selectorType) {
        return switch (selectorType) {
            case ANDROID -> new AndroidSelector();
            case IOS -> new IOSSelector();
        };
    }
}
