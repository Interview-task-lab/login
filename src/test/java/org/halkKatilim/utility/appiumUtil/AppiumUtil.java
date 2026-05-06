package org.halkKatilim.utility.appiumUtil;

import org.halkKatilim.enums.Platform;
import org.halkKatilim.driver.Driver;
import org.halkKatilim.context.SessionContext;
import org.openqa.selenium.*;
import java.util.*;
import java.util.function.Function;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.util.stream.IntStream;


import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.utility.appiumUtil.AppiumUtilText.*;
import static org.testng.Assert.fail;

@Slf4j
@Component
public class AppiumUtil {

    private final SessionContext sessionContext;
    private final Driver driverBean;


    public AppiumUtil(SessionContext sessionContext, Driver driverBean) {
        this.sessionContext = sessionContext;
        this.driverBean = driverBean;
    }

    private void waitForElementToBePresence(By locator) {
        try {
            new WebDriverWait(sessionContext.getDriver(), Duration.ofSeconds(Driver.DEFAULT_WAIT))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception ignored) {
        }
    }

    public AppiumUtil waitUntilElementLoad(String key) {
        By by = sessionContext.getSelector().getElementInfoToBy(key);
        waitForElementToBePresence(by);
        Optional.of(safeFindElementAndWait(key))
                .filter(WebElement::isDisplayed)
                .ifPresentOrElse(el -> log.info(ELEMENT_VISIBLE, key), () -> fail(String.format(ELEMENT_NOT_VISIBLE, key)));
        return this;
    }

    private WebElement safeFindElementAndWait(String key) {
        By by = sessionContext.getSelector().getElementInfoToBy(key);
        return sessionContext.getDriver().findElement(by);
    }

    public List<WebElement> safeFindElementsAndWait(String key) {
        try {
            By by = sessionContext.getSelector().getElementInfoToBy(key);
            return sessionContext.getDriver().findElements(by).stream().limit(20).toList();
        } catch (Exception e) {
            return List.of();
        }
    }

    public AppiumUtil clickElement(String key) {
        WebElement element = safeFindElementAndWait(key);
        try {
            element.click();
            log.info(CLICKED, key);
        } catch (Exception e) {
            logErrorAndFail(String.format(CLICK_FAILED, key), e);
        }
        return this;
    }

    private AppiumUtil fillInputBase(String key, String text, Function<String, WebElement> finder, boolean clear, boolean enter, String errorMessageTemplate) {
        WebElement element = finder.apply(key);
        if (element != null) {
            executeClearAndFill(element, key, text, clear, enter);
        } else if (errorMessageTemplate != null) {
            logErrorAndFail(String.format(errorMessageTemplate, key));
        }
        return this;
    }

    private void executeClearAndFill(WebElement element, String key, String text, boolean hideKeyboard, boolean pressEnter) {
        try {
            element.click();
            element.clear();
            element.sendKeys(pressEnter ? text + Keys.ENTER : text);

            if (hideKeyboard) {
                hideKeyboardIfNeeded();
            }

            log.info(INPUT_FILLED, key, text);
        } catch (Exception e) {
            logErrorAndFail(String.format(INPUT_FAILED, key), e);
        }
    }

    public void hideKeyboardIfNeeded() {
        Platform platform = driverBean.getPlatformForThread();
        try {
            switch (platform) {
                case ANDROID -> sessionContext.getDriver().executeScript("mobile: hideKeyboard");
                case IOS -> sessionContext.getDriver().executeScript("mobile: tap", Map.of("x", 387, "y", 450));
            }
        } catch (Exception e) {
            log.debug(KEYBOARD_HIDE_FAILED, e.getMessage());
        }
    }


    public AppiumUtil clearAndFillInputWithScroll(String key, String text) {
        return fillInputBase(key, text, this::scrollUntilVisible, true, false, ELEMENT_NOT_FOUND_AFTER_SCROLL);
    }

    public void clearAndFillInputHideKeyboard(String key, String text) {
        fillInputBase(key, text, this::safeFindElementAndWait, true, false, ELEMENT_NOT_FOUND);
    }

    public AppiumUtil clearAndFillInputWithEnter(String key, String text) {
        return fillInputBase(key, text, this::safeFindElementAndWait, false, true, null);
    }

    public void clickByText(String key, String text) {
        String expected = normalizeText(text);
        List<WebElement> elements = safeFindElementsAndWait(key);
        findMatchingElement(elements, expected).ifPresentOrElse(
                match -> {
                    match.click();
                    log.info(CLICKED_BY_TEXT, text);
                },
                () -> logErrorAndFail(String.format(TEXT_NOT_FOUND, text))
        );
    }

    private Optional<WebElement> findMatchingElement(List<WebElement> elements, String expected) {
        return elements.stream()
                .filter(e -> {
                    String actual = resolveText(e);
                    return actual != null &&
                            expected.equalsIgnoreCase(normalizeText(actual));
                })
                .findFirst();
    }

    private String resolveText(WebElement e) {
        try {
            String attribute = (driverBean.getPlatformForThread() == Platform.ANDROID) ? "text" : "label";
            return e.getAttribute(attribute);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String normalizeText(String text) {
        if (text == null) return null;
        return text.trim().replace("\u00A0", " ").replaceAll("\\s+", " ");
    }

    public void clickIfExist(String key) {
        By by = sessionContext.getSelector().getElementInfoToBy(key);
        try {
            sessionContext.getDriver().manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(5));
            WebElement element = sessionContext.getDriver().findElement(by);
            if (element.isDisplayed()) {
                element.click();
                log.info(ELEMENT_FOUND_AND_CLICKED, key);
            }
        } catch (Exception ignored) {
            log.debug(ELEMENT_NOT_FOUND_SKIPPING, key);
        } finally {
            sessionContext.getDriver().manage().timeouts().implicitlyWait(java.time.Duration.ofSeconds(15));
        }
    }

    private void logErrorAndFail(String message) {
        log.error(message);
        fail(message);
    }

    private void logErrorAndFail(String message, Throwable throwable) {
        log.error(ERROR_LOG_WITH_EXCEPTION, message, throwable.getMessage());
        fail(message);
    }

    private void scrollDown() {
        if (driverBean.getPlatformForThread() == Platform.ANDROID) {
            scrollDownAndroid();
        } else {
            scrollDownIOS();
        }
    }

    private void scrollDownAndroid() {
        Dimension size = sessionContext.getDriver().manage().window().getSize();
        sessionContext.getDriver().executeScript("mobile: scrollGesture", Map.of("left", size.width / 4, "top", size.height / 4, "width", size.width / 2, "height", size.height / 2, "direction", "down", "percent", 0.85));
    }

    private void scrollDownIOS() {
        sessionContext.getDriver().executeScript("mobile: swipe", Map.of("direction", "up"));
    }

    private WebElement scrollUntilVisible(String key) {
        return IntStream.range(0, 8)
                .mapToObj(i -> Optional.of(safeFindElementAndWait(key))
                        .orElseGet(() -> {
                            scrollDown();
                            return null;
                        }))
                .findFirst()
                .orElse(null);
    }
}
