package org.halkKatilim.selector;

import io.appium.java_client.AppiumBy;
import org.halkKatilim.constant.ElementInfo;
import org.openqa.selenium.By;

public class IOSSelector implements Selector {

    @Override
    public By getElementInfoToBy(ElementInfo elementInfo) {
        return switch (elementInfo.getIosType()) {
            case "xpath" -> By.xpath(elementInfo.getIosValue());
            case "accessibilityId" -> AppiumBy.accessibilityId(elementInfo.getIosValue());
            case "name" -> AppiumBy.name(elementInfo.getIosValue());
            default -> null;
        };
    }
}
