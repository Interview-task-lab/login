package org.halkKatilim.enums;

import lombok.Getter;

@Getter
public enum Customer {

    RETAIL_USER("1063", "", "121212", "123456"),
    RETAIL_USER_IOS("1033", "", "121212", "123456"),

    CORPORATE_USER("1197", "33428051118", "121212", "123456"),
    CORPORATE_USER_IOS("100046", "32845446736", "121212", "123456");

    private final String number;
    private final String msisdn;
    private final String password;
    private final String smsCode;

    Customer(String number, String msisdn, String password, String smsCode) {
        this.number = number;
        this.msisdn = msisdn;
        this.password = password;
        this.smsCode = smsCode;
    }

}
