package org.halkKatilim.tests.base;

import org.halkKatilim.constant.SelectorType;
import org.halkKatilim.deviceConfig.DeviceContext;
import org.halkKatilim.deviceConfig.DeviceSpec;
import org.halkKatilim.enums.Platform;
import org.halkKatilim.selector.SelectorFactory;
import org.halkKatilim.driver.Driver;
import org.halkKatilim.utility.appiumUtil.AppiumUtil;
import org.halkKatilim.utility.helpers.AppUtils;
import org.halkKatilim.utility.helpers.DeviceManager;
import org.halkKatilim.utility.helpers.SuiteManager;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.Locale;

import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.boot.test.context.SpringBootTest;
import org.halkKatilim.HalkBankAutomationApplication;
import org.halkKatilim.context.SessionContext;
import org.halkKatilim.deviceConfig.DeviceManagement;
import lombok.extern.slf4j.Slf4j;

import static org.halkKatilim.tests.base.BaseTestText.*;
import static org.testng.AssertJUnit.assertNotNull;

@Slf4j
@SpringBootTest(classes = HalkBankAutomationApplication.class)
public class BaseTest extends AbstractTestNGSpringContextTests {

    protected SessionContext sessionContext;
    protected DeviceContext deviceContext;
    protected AppiumUtil appiumUtilInstance;
    protected DeviceManagement deviceManagement;
    protected Driver driver;
    protected DeviceManager deviceManager;
    protected AppUtils appUtils;
    protected SuiteManager suiteManager;
    protected SelectorFactory selectorFactory;
    protected TestResult suiteTestResult;

    @BeforeClass(alwaysRun = true)
    public void setupTestDependencies() {
        assertNotNull(applicationContext);
        this.sessionContext = applicationContext.getBean(SessionContext.class);
        this.deviceContext = applicationContext.getBean(DeviceContext.class);
        this.appiumUtilInstance = applicationContext.getBean(AppiumUtil.class);
        this.deviceManagement = applicationContext.getBean(DeviceManagement.class);
        this.driver = applicationContext.getBean(Driver.class);
        this.deviceManager = applicationContext.getBean(DeviceManager.class);
        this.appUtils = applicationContext.getBean(AppUtils.class);
        this.suiteManager = applicationContext.getBean(SuiteManager.class);
        this.selectorFactory = applicationContext.getBean(SelectorFactory.class);
        this.suiteTestResult = applicationContext.getBean(TestResult.class);
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"device", "platform"})
    public void setUp(@Optional("pixel7") String device, @Optional("android") String platform) {
        log.info(SETTING_UP_TEST, device, platform);

        DeviceSpec spec = new DeviceSpec(device, platform);
        deviceContext.set(spec);

        deviceManager.prepare(device, platform);
        driver.setUpByConfig();

        sessionContext.setDriver(driver.getDriver());
        initSelectorAndUtils();

        appUtils.ensureAppInstalled(sessionContext.getDriver());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        log.info(TEARING_DOWN_TEST);

        if (result.getStatus() == ITestResult.SUCCESS) {
            suiteTestResult.incrementPassed();
        } else if (result.getStatus() == ITestResult.FAILURE) {
            suiteTestResult.incrementFailed();
        } else if (result.getStatus() == ITestResult.SKIP) {
            suiteTestResult.incrementSkipped();
        }

        driver.quitDriver();
        deviceContext.clear();

        sessionContext.removeDriver();
        sessionContext.removeWait();
        sessionContext.removeSelector();
        sessionContext.removeAppiumUtil();
    }

    @AfterTest(alwaysRun = true)
    @Parameters({"platform"})
    public void afterTestCleanup(@Optional("android") String platform) {
        log.info(TEST_GROUP_FINISHED, platform);
        deviceManagement.stopPlatformIfUsed(Platform.valueOf(platform.toUpperCase(Locale.ENGLISH)));
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        log.info(SUITE_CLEANUP);
        suiteManager.cleanupAfterSuite();
        handleReportGeneration();
    }

    private void handleReportGeneration() {
        int total = suiteTestResult.getTotalCount();

        if (total > 0) {
            double successRate = suiteTestResult.getSuccessRate();
            log.info(SUCCESS_RATE, String.format("%.2f", successRate));

            if (successRate < 76) {
                log.warn(LOW_SUCCESS_RATE);
                suiteManager.createReport();
            } else {
                log.info(HIGH_SUCCESS_RATE, String.format("%.2f", successRate));
            }
        } else {
            log.warn(NO_TESTS_EXECUTED);
        }
    }

    private void initSelectorAndUtils() {
        sessionContext.setSelector(selectorFactory.createElementHelper(
                driver.getPlatformForThread() == Platform.ANDROID
                        ? SelectorType.ANDROID
                        : SelectorType.IOS
        ));

        sessionContext.setAppiumUtil(appiumUtilInstance);

        sessionContext.setWait(new FluentWait<>(sessionContext.getDriver())
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class));
    }
}
