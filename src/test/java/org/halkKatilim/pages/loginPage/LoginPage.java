package org.halkKatilim.pages.loginPage;

import org.halkKatilim.context.SessionContext;
import org.halkKatilim.deviceConfig.DeviceContext;
import org.halkKatilim.deviceConfig.DeviceManagement;
import org.halkKatilim.enums.Language;
import org.halkKatilim.enums.UserType;
import org.halkKatilim.enums.Customer;
import org.halkKatilim.pages.BasePages;
import org.halkKatilim.utility.appiumUtil.AppiumUtil;
import org.openqa.selenium.WebElement;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.halkKatilim.pages.loginPage.LoginPageText.*;
import static org.testng.Assert.assertFalse;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class LoginPage extends BasePages {

    public LoginPage(SessionContext sessionContext,
                     DeviceContext deviceContext,
                     AppiumUtil appiumUtilInstance,
                     DeviceManagement deviceManagement) {
        super(sessionContext, deviceContext, appiumUtilInstance, deviceManagement);
    }

    public void loginToApplication(String customerKey, String langKey, String userTypeKey) {
        UserType userType = UserType.valueOf(userTypeKey.toUpperCase());
        Language language = Language.valueOf(langKey);

        log.info(LOG_LOGIN_START, userType, customerKey, langKey);
        deviceContext.setLanguage(language);

        handleInitialLanguageSelection(language);
        performLoginSequence(userType, customerKey);
    }

    private void performLoginSequence(UserType userType, String customerKey) {
        LoginContext context = prepareLoginContext(userType, customerKey);

        appiumUtilInstance.clickElement("buttonLoginItem");
        context.credentialFiller().run();

        appiumUtilInstance.clickElement("buttonActivationItem")
                .waitUntilElementLoad("inputSmsOtp");

        completeOtpVerification(context.customer().getSmsCode());
    }

    private void handleInitialLanguageSelection(Language language) {
        appiumUtilInstance.clickElement("continueButtonItem")
                .clickElement("buttonLanguageItem")
                .clickByText("languageListItem", language.getDisplay());
    }

    private LoginContext prepareLoginContext(UserType userType, String customerKey) {
        Customer customer = Customer.valueOf(customerKey.toUpperCase());
        return switch (userType) {
            case RETAIL -> new LoginContext(customer, () -> fillRetailCredentials(customer));
            case CORPORATE -> new LoginContext(customer, () -> fillCorporateCredentials(customer));
        };
    }

    private void fillRetailCredentials(Customer customer) {
        log.info(LOG_LOGIN_RETAIL_FLOW, customer.name());
        appiumUtilInstance
                .clearAndFillInputWithScroll("inputCustomerNumber", customer.getNumber())
                .clearAndFillInputHideKeyboard("inputPassword", customer.getPassword());
    }

    private void fillCorporateCredentials(Customer customer) {
        log.info(LOG_LOGIN_CORPORATE_FLOW, customer.name());
        appiumUtilInstance
                .clickElement("corporateUserTab")
                .waitUntilElementLoad("inputMsisdnNumber")
                .clearAndFillInputWithScroll("inputCustomerNumber", customer.getNumber())
                .clearAndFillInputWithScroll("inputMsisdnNumber", customer.getMsisdn())
                .clearAndFillInputWithEnter("inputPassword", customer.getPassword())
                .hideKeyboardIfNeeded();
    }

    private void completeOtpVerification(String smsCode) {
        log.info(LOG_OTP_FLOW_START);
        appiumUtilInstance
                .waitUntilElementLoad("smsOtpComponent")
                .clearAndFillInputWithScroll("inputSmsOtp", smsCode)
                .clickElement("smsOtpButtonSendItem")
                .clickIfExist("afterLoginPopup");
        assertElementsExists();
        log.info(LOG_OTP_FLOW_COMPLETED);
    }

    private void assertElementsExists() {
        List<WebElement> elements = appiumUtilInstance.safeFindElementsAndWait("pageTitleHomepage");
        assertFalse(elements.isEmpty(), "❌ Element not found for key: " + "pageTitleHomepage");
        log.info("✅ Element(s) found for key: {} (count={})", "pageTitleHomepage", elements.size());
    }
}