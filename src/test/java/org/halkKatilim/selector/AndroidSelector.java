package org.halkKatilim.selector;

import org.halkKatilim.constant.ElementInfo;
import org.openqa.selenium.By;

public class AndroidSelector implements Selector {

    @Override
    public By getElementInfoToBy(ElementInfo elementInfo) {
        return switch (elementInfo.getAndroidType()) {
            case "id" -> By.id(elementInfo.getAndroidValue());
            case "xpath" -> By.xpath(elementInfo.getAndroidValue());
            default -> null;
        };
    }
}
