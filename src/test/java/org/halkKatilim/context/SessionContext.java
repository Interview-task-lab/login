package org.halkKatilim.context;

import io.appium.java_client.AppiumDriver;
import org.halkKatilim.selector.Selector;
import org.halkKatilim.utility.appiumUtil.AppiumUtil;
import org.openqa.selenium.support.ui.FluentWait;
import org.springframework.stereotype.Component;

@Component
public class SessionContext {

    private final ThreadLocal<AppiumDriver> appiumDriver = new ThreadLocal<>();
    private final ThreadLocal<FluentWait<AppiumDriver>> appiumFluentWait = new ThreadLocal<>();
    private final ThreadLocal<Selector> selector = new ThreadLocal<>();
    private final ThreadLocal<AppiumUtil> appiumUtil = new ThreadLocal<>();

    public AppiumDriver getDriver() {
        return appiumDriver.get();
    }

    public void setDriver(AppiumDriver driver) {
        this.appiumDriver.set(driver);
    }

    public void removeDriver() {
        this.appiumDriver.remove();
    }

    public FluentWait<AppiumDriver> getWait() {
        return appiumFluentWait.get();
    }

    public void setWait(FluentWait<AppiumDriver> wait) {
        this.appiumFluentWait.set(wait);
    }

    public void removeWait() {
        this.appiumFluentWait.remove();
    }

    public Selector getSelector() {
        return selector.get();
    }

    public void setSelector(Selector selector) {
        this.selector.set(selector);
    }

    public void removeSelector() {
        this.selector.remove();
    }
    public void setAppiumUtil(AppiumUtil appiumUtil) {
        this.appiumUtil.set(appiumUtil);
    }

    public void removeAppiumUtil() {
        this.appiumUtil.remove();
    }
}
