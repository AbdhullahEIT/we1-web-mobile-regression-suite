package org.we1Customer.AutomationFrameWork;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.HomePage;

public class HomePageTest extends BaseTest {
	
	@Test
    public void verifyHomePageBasicFlow() {

        HomePage home = new HomePage(driver);

        // Wallet visible
        Assert.assertTrue(home.isWalletDisplayed(), "Wallet balance not visible");

        // Search
        home.clickSearch();
        driver.navigate().back();

        // Category tabs
        home.selectTransportTab();
        home.selectDeliveryTab();
        home.selectProviderTab();

        // Services
        home.selectBikeRide();
        driver.navigate().back();

        home.selectTaxiRide();
        driver.navigate().back();

        // Wallet actions
        home.clickTopUp();
        driver.navigate().back();

        home.clickHistory();
        driver.navigate().back();

        home.clickPay();
        driver.navigate().back();
    }

}
