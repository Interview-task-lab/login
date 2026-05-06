package org.halkKatilim.pages;


import org.halkKatilim.context.SessionContext;
import org.halkKatilim.deviceConfig.DeviceContext;
import org.halkKatilim.utility.appiumUtil.AppiumUtil;

import org.halkKatilim.deviceConfig.DeviceManagement;

public abstract class BasePages {
    protected final SessionContext sessionContext;
    protected final DeviceContext deviceContext;
    protected final AppiumUtil appiumUtilInstance;
    protected final DeviceManagement deviceManagement;

    protected BasePages(SessionContext sessionContext,
                        DeviceContext deviceContext,
                        AppiumUtil appiumUtilInstance,
                        DeviceManagement deviceManagement) {
        this.sessionContext = sessionContext;
        this.deviceContext = deviceContext;
        this.appiumUtilInstance = appiumUtilInstance;
        this.deviceManagement = deviceManagement;
    }
}
