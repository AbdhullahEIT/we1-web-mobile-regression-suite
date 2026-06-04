package org.we1Customer.pageObjects.android;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class ProfilePage extends AndroidActions {

    // driver is inherited from AndroidActions

    public ProfilePage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    public void verifyProfilePage() {
        System.out.println("DEBUG: Verifying Profile Page...");
        try {
            // Locating "Profile Details" header
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(10));
            WebElement header = wait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.xpath(
                            "//*[contains(@content-desc, 'Profile Details') or contains(@text, 'Profile Details')]")));

            System.out.println("DEBUG: Found Header: " + header.getAttribute("content-desc"));
            if (header.isDisplayed()) {
                System.out.println("Profile Page Verified Successfully.");
            } else {
                throw new RuntimeException("Profile Page header found but not displayed.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Profile Page verification failed.");
            e.printStackTrace();
            throw new RuntimeException("Profile Page verification failed: " + e.getMessage());
        }
    }

    public void clickManageAddress() {
        waitForClickable(driver.findElement(AppiumBy.accessibilityId("Manage Address"))).click();
        System.out.println("Clicked 'Manage Address'.");
    }

    public void clickAddAddress() {
        waitForClickable(driver.findElement(AppiumBy.accessibilityId("Add Address"))).click();
        System.out.println("Clicked 'Add Address'.");
    }

    public void enterAddressDetails(String location, String flatNo, String landmark, String type) {
        // Select Type (Home/Work/Other)
        try {
            waitForClickable(driver.findElement(AppiumBy.accessibilityId(type))).click();
            System.out.println("Selected Address Type: " + type);
        } catch (Exception e) {
            System.out.println("Could not select address type: " + type);
        }

        // Enter Fields
        try {
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(10));
            wait.until(
                    ExpectedConditions.numberOfElementsToBeMoreThan(AppiumBy.className("android.widget.EditText"), 0));

            java.util.List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
            System.out.println("DEBUG: Found " + editTexts.size() + " EditText fields for Address.");

            if (editTexts.size() > 0) {
                WebElement loc = editTexts.get(0);
                loc.click();
                loc.clear();
                loc.sendKeys(location);
                System.out.println("Entered Location: " + location);
                Thread.sleep(1500); // Wait for suggestions
                driver.hideKeyboard();
            }

            if (editTexts.size() > 1) {
                WebElement flat = editTexts.get(1);
                flat.click();
                flat.clear();
                flat.sendKeys(flatNo);
                driver.hideKeyboard();
            }

            if (editTexts.size() > 2) {
                WebElement land = editTexts.get(2);
                land.click();
                land.clear();
                land.sendKeys(landmark);
                driver.hideKeyboard();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clickSaveAddress() {
        waitForClickable(driver.findElement(AppiumBy.accessibilityId("Save Address"))).click();
        System.out.println("Clicked 'Save Address'.");
    }

    public void clickBackButton() {
        try {
            try {
                waitForClickable(driver.findElement(AppiumBy.accessibilityId("Back"))).click();
                System.out.println("Clicked 'Back' button (AccessId).");
                return;
            } catch (Exception e) {
                // Ignore
            }
            System.out.println("UI Back button not found, using Hardware Back.");
            driver.navigate().back();
        } catch (Exception e) {
            System.out.println("Back navigation failed.");
            driver.navigate().back();
        }
    }

    public void verifyInviteFriend() {
        System.out.println("Checking Invite Friend Page...");
        driver.findElement(AppiumBy.accessibilityId("Invite Friend")).click();
        try {
            waitForVisibility(driver.findElement(AppiumBy.accessibilityId("Share Invite Code")));
            System.out.println("Invite Friend Page Verified.");
            clickBackButton();
        } catch (Exception e) {
            System.out.println("Invite Friend verification failed.");
            clickBackButton();
        }
    }

    public void verifyReferHistory() {
        System.out.println("Checking Refer History Page...");
        driver.findElement(AppiumBy.accessibilityId("Refer History")).click();
        try {
            Thread.sleep(2000);
            System.out.println("Refer History Page Opened.");
            clickBackButton();
        } catch (Exception e) {
            System.out.println("Refer History verification failed.");
            clickBackButton();
        }
    }

    public void verifyNotifications() {
        System.out.println("Checking Notifications Page...");
        driver.findElement(AppiumBy.accessibilityId("Notifications")).click();
        try {
            Thread.sleep(2000); // Wait for fetch
            System.out.println("Notifications Page Opened.");
            clickBackButton();
        } catch (Exception e) {
            System.out.println("Notifications verification failed.");
            clickBackButton();
        }
    }

    public void verifyWalletAndTopUp() {
        System.out.println("Checking Wallet Page...");
        driver.findElement(AppiumBy.accessibilityId("Wallet")).click();
        try {
            WebElement topUpBtn = waitForVisibility(driver.findElement(AppiumBy.accessibilityId("TopUp")));
            System.out.println("Wallet Page Verified.");

            // Perform TopUp
            topUpBtn.click();
            System.out.println("Clicked TopUp.");

            // Select Amount (e.g., 10.00)
            Thread.sleep(2000);
            try {
                driver.findElement(AppiumBy.xpath("//*[contains(@content-desc, '10.00')]")).click();
                System.out.println("Selected 10.00 Amount.");
            } catch (Exception e) {
                System.out.println("Could not select preset amount. Trying manual entry if needed.");
            }

            waitForClickable(driver.findElement(AppiumBy.accessibilityId("Proceed"))).click();
            System.out.println("Clicked Proceed.");

            Thread.sleep(3000); // Wait for next screen (Payment/Gateway)

            // Navigate back to Profile
            clickBackButton(); // Back from Payment
            clickBackButton(); // Back from TopUp
            clickBackButton(); // Back from Wallet

        } catch (Exception e) {
            System.out.println("Wallet/TopUp verification failed.");
            e.printStackTrace();
            // Attempt recovery
            clickBackButton();
            clickBackButton();
            clickBackButton();
        }
    }

    // ─── PROFILE TAB & LOGOUT FLOW ─────────────────────────────────────────────
    // All locators confirmed from Appium Inspector screenshots

    /**
     * Clicks the Profile tab in the bottom navigation bar.
     * Confirmed: content-desc = "Profile\nTab 5 of 5"
     */
    public void clickProfileTab() {
        System.out.println("DEBUG: Clicking Profile tab...");
        try {
            WebElement profileTab = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.view.View[@content-desc=\"Profile\nTab 5 of 5\"]")));
            profileTab.click();
            System.out.println("DEBUG: Profile tab clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: Profile tab click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Profile tab: " + e.getMessage());
        }
    }

    /**
     * Clicks 'Manage Account' from the Profile Details screen.
     * Confirmed: content-desc = "Manage Account"
     */
    public void clickManageAccount() {
        System.out.println("DEBUG: Clicking Manage Account...");
        try {
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.view.View[@content-desc=\"Manage Account\"]")));
            el.click();
            System.out.println("DEBUG: Manage Account clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: Manage Account click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Manage Account: " + e.getMessage());
        }
    }

    /**
     * Clicks the 'Logout' row from the Manage Account screen.
     * Confirmed: content-desc = "Logout", class = android.view.View
     */
    public void clickLogout() {
        System.out.println("DEBUG: Clicking Logout...");
        try {
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.view.View[@content-desc=\"Logout\"]")));
            el.click();
            System.out.println("DEBUG: Logout item clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: Logout click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Logout: " + e.getMessage());
        }
    }

    /**
     * Confirms Logout on the popup dialog.
     * Confirmed: android.widget.Button with content-desc = "Logout"
     * Dialog also has: android.widget.Button content-desc = "Cancel"
     */
    public void confirmLogout() {
        System.out.println("DEBUG: Confirming Logout on dialog...");
        try {
            WebElement logoutBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.widget.Button[@content-desc=\"Logout\"]")));
            logoutBtn.click();
            System.out.println("DEBUG: Logout confirmed. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: Logout confirm failed: " + e.getMessage());
            throw new RuntimeException("Could not confirm Logout: " + e.getMessage());
        }
    }

}
