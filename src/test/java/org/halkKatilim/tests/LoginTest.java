package org.halkKatilim.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.halkKatilim.pages.loginPage.LoginPage;
import org.halkKatilim.tests.base.BaseTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import static org.testng.AssertJUnit.assertNotNull;

@Feature("Login Flow Tests")
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeClass(alwaysRun = true)
    public void setupLoginTest() {
        assertNotNull(applicationContext);
        this.loginPage = applicationContext.getBean(LoginPage.class);
    }

    // =========================================================================
    // ANDROID TESTS (Group: android)
    // =========================================================================

    @Test(description = "Android: Login with Retail Customer in English", groups = "android")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using English language on Android.")
    @Parameters({"device", "platform"})
    public void testAndroid_RetailLogin_English() {
        loginPage.loginToApplication("RETAIL_USER", "ENGLISH", "RETAIL");
    }

    @Test(description = "Android: Login with Retail Customer in Turkish", groups = "android")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using Turkish language on Android.")
    @Parameters({"device", "platform"})
    public void testAndroid_RetailLogin_Turkish() {
        loginPage.loginToApplication("RETAIL_USER", "TURKISH", "RETAIL");
    }

    @Test(description = "Android: Login with Corporate Customer in English", groups = "android")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using English language on Android.")
    @Parameters({"device", "platform"})
    public void testAndroid_CorporateLogin_English() {
        loginPage.loginToApplication("CORPORATE_USER", "ENGLISH", "CORPORATE");
    }

    @Test(description = "Android: Login with Corporate Customer in Turkish", groups = "android")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using Turkish language on Android.")
    @Parameters({"device", "platform"})
    public void testAndroid_CorporateLogin_Turkish() {
        loginPage.loginToApplication("CORPORATE_USER", "TURKISH", "CORPORATE");
    }

    // =========================================================================
    // IOS TESTS (Group: ios)
    // =========================================================================

    @Test(description = "iOS: Login with Retail Customer in English", groups = "ios")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using English language on iOS.")
    @Parameters({"device", "platform"})
    public void testIos_RetailLogin_English() {
        loginPage.loginToApplication("RETAIL_USER_IOS", "ENGLISH", "RETAIL");
    }

    @Test(description = "iOS: Login with Retail Customer in Turkish", groups = "ios")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using Turkish language on iOS.")
    @Parameters({"device", "platform"})
    public void testIos_RetailLogin_Turkish() {
        loginPage.loginToApplication("RETAIL_USER_IOS", "TURKISH", "RETAIL");
    }

    @Test(description = "iOS: Login with Corporate Customer in English", groups = "ios")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using English language on iOS.")
    @Parameters({"device", "platform"})
    public void testIos_CorporateLogin_English() {
        loginPage.loginToApplication("CORPORATE_USER_IOS", "ENGLISH", "CORPORATE");
    }

    @Test(description = "iOS: Login with Corporate Customer in Turkish", groups = "ios")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies login using Turkish language on iOS.")
    @Parameters({"device", "platform"})
    public void testIos_CorporateLogin_Turkish() {
        loginPage.loginToApplication("CORPORATE_USER_IOS", "TURKISH", "CORPORATE");
    }
}
