package org.halkKatilim.pages.loginPage;

import org.halkKatilim.enums.Customer;

record LoginContext(Customer customer, Runnable credentialFiller) {}