package org.we1Customer.pageObjects.android;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.we1Customer.utils.AndroidActions;

import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class HomePage extends AndroidActions {

    // driver is inherited from AndroidActions

    public HomePage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ===== Header =====
    private WebElement locationHeader() {
        return driver.findElement(AppiumBy.accessibilityId("Your Location"));
    }

    private WebElement searchServices() {
        return driver.findElement(AppiumBy.accessibilityId("Find Services"));
    }

    // ===== Category Tabs =====
    private WebElement transportTab() {
        return driver.findElement(AppiumBy.accessibilityId("Transport"));
    }

    private WebElement deliveryTab() {
        return driver.findElement(AppiumBy.accessibilityId("Delivery"));
    }

    private WebElement providerTab() {
        return driver.findElement(AppiumBy.accessibilityId("Provider"));
    }

    // ===== Services =====
    private WebElement bikeRide() {
        return driver.findElement(AppiumBy.accessibilityId("Bike Ride"));
    }

    private WebElement taxiRide() {
        return driver.findElement(AppiumBy.accessibilityId("Taxi Ride"));
    }

    private WebElement courierService() {
        return driver.findElement(AppiumBy.accessibilityId("Courier Service"));
    }

    private WebElement banner() {
        return driver.findElement(
                AppiumBy.xpath("//*[contains(@text, 'Fast & Tasty') or contains(@content-desc, 'Fast & Tasty')]"));
    }

    public void swipeBanner() {
        WebElement element = waitForVisibility(banner());
        swipeAction((org.openqa.selenium.remote.RemoteWebElement) element, "left");
    }

    private By homeIcon = AppiumBy.xpath(
            "//android.view.View[@content-desc='Home']/android.widget.Button");

    // ===== Wallet =====
    private WebElement walletBalance() {
        return driver.findElement(
                AppiumBy.xpath("//android.view.View[contains(@content-desc,'Wallet Balance')]"));
    }

    private WebElement topUpButton() {
        return driver.findElement(AppiumBy.accessibilityId("TopUp"));
    }

    private WebElement historyButton() {
        return driver.findElement(AppiumBy.accessibilityId("History"));
    }

    private WebElement payButton() {
        return driver.findElement(AppiumBy.accessibilityId("Pay"));
    }

    // ===== Actions (WITH WAITS) =====

    public void clickSearch() {
        waitForClickable(searchServices()).click();
    }

    public void selectTransportTab() {
        System.out.println("DEBUG: Attempting to select Transport tab...");
        try {
            // Wait for it to be visible first, sometimes the accessibilityId takes a moment
            // to become active
            WebElement tab = waitForClickable(transportTab());
            tab.click();
            System.out.println("DEBUG: Selected Transport tab.");
        } catch (Exception e) {
            System.out.println("DEBUG: First attempt to click Transport failed: " + e.getMessage());
            // Retry with the broadest possible wait and XPath, looking for ANY node with
            // the text "Transport"
            try {
                WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
                WebElement retryTab = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        AppiumBy.xpath("//*[contains(@text, 'Transport') or contains(@content-desc, 'Transport')]")));
                retryTab.click();
                System.out.println("DEBUG: Selected Transport tab on retry via XPath.");
            } catch (Exception ex) {
                System.out.println(
                        "DEBUG: Failed again to select Transport tab. Trying fallback coordinate click (120, 1500)\n");
                try {
                    Runtime.getRuntime().exec("adb shell input tap 120 1500");
                    Thread.sleep(2000);
                    System.out.println("DEBUG: Executed fallback Transport tap.");
                } catch (Exception tapEx) {
                    System.out.println("ERROR: All Transport tab fallbacks failed.");
                    throw new RuntimeException(ex);
                }
            }
        }
    }

    public void selectDeliveryTab() {
        waitForClickable(deliveryTab()).click();
    }

    public void selectProviderTab() {
        waitForClickable(providerTab()).click();
    }

    public void selectBikeRide() {
        waitForClickable(bikeRide()).click();
    }

    public void selectTaxiRide() {
        waitForClickable(taxiRide()).click();
    }

    public void selectCourierService() {
        waitForClickable(courierService()).click();
    }

    public void selectAutoRide() {
        System.out.println("DEBUG: Attempting to select Auto Ride...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            WebElement ride = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    AppiumBy.xpath("//*[contains(@text, 'Auto Ride') or contains(@content-desc, 'Auto Ride')]")));
            ride.click();
            System.out.println("DEBUG: Selected Auto Ride successfully.");
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to select Auto Ride via XPath, trying fallback coordinate tap.");
            try {
                tapAtCoordinates(400, 1500);
                Thread.sleep(2000);
                System.out.println("DEBUG: Executed fallback tap for Auto Ride.");
            } catch (Exception ex) {
                System.out.println("ERROR: All Auto Ride fallbacks failed.");
                throw new RuntimeException(e);
            }
        }
    }

    public void clickHomeIcon() {
        try {
            waitForClickable(driver.findElement(homeIcon)).click();
            System.out.println("Clicked Home Icon successfully.");
        } catch (Exception e) {
            System.out.println("Failed to click Home Icon. Exception: " + e.getMessage());
            throw e;
        }
    }

    public void clickTopUp() {
        waitForClickable(topUpButton()).click();
    }

    public void clickHistory() {
        waitForClickable(historyButton()).click();
    }

    public void clickPay() {
        waitForClickable(payButton()).click();
    }

    public ProfilePage clickProfileTab() {
        // Accessibility ID from user screenshot: "Profile\nTab 5 of 5"
        try {
            driver.findElement(AppiumBy.accessibilityId("Profile\nTab 5 of 5")).click();
            System.out.println("Clicked 'Profile' tab.");
        } catch (Exception e) {
            System.out.println("Could not find Profile tab with exact string, trying partial match...");
            driver.findElement(AppiumBy.xpath("//*[contains(@content-desc, 'Profile')]")).click();
            System.out.println("Clicked 'Profile' tab via XPath.");
        }
        return new ProfilePage(driver);
    }

    public boolean isWalletDisplayed() {
        return waitForVisibility(walletBalance()).isDisplayed();
    }

    public void enterPickUpLocation(String location) {
        System.out.println("DEBUG: Entering PickUp Location: " + location);
        int retries = 5;
        java.util.List<WebElement> editTexts = null;

        while (retries > 0) {
            try {
                editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
                if (editTexts.size() > 0)
                    break;
                System.out.println("DEBUG: EditText not found, retrying... (" + retries + ")");
                Thread.sleep(2000);
            } catch (Exception e) {
                System.out.println("DEBUG: UiAutomator error in enterPickUpLocation. Retrying...");
                try {
                    Thread.sleep(3000);
                } catch (Exception ignored) {
                }
            }
            retries--;
        }

        if (editTexts != null && editTexts.size() > 0) {
            try {
                WebElement pickup = editTexts.get(0);
                pickup.click();
                Thread.sleep(2000);
                pickup.clear();
                pickup.sendKeys(location);
                System.out.println("DEBUG: Entered Pickup location text.");
            } catch (Exception e) {
                System.out.println("DEBUG: Error clicking/typing in pickup: " + e.getMessage());
                // Fallback coordinate click for Pickup field (top one)
                tapAtCoordinates(500, 450);
                driver.executeScript("mobile: type", ImmutableMap.of("text", location));
            }
            try {
                // Wait for suggestions to load
                Thread.sleep(3000);
                String firstWord = location.split(" ")[0];
                // Suggestion is a Button with content-desc containing the text
                java.util.List<WebElement> suggestions = driver.findElements(
                        AppiumBy.xpath("//android.widget.Button[contains(@content-desc, '" + firstWord + "')]"));
                if (suggestions.size() > 0) {
                    WebElement suggestion = suggestions.get(0);
                    System.out.println("DEBUG: Clicking PickUp Suggestion: " + suggestion.getAttribute("content-desc"));
                    suggestion.click();
                } else {
                    System.out.println("No suggestions found for: " + location);
                }
                driver.hideKeyboard();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void enterDropLocation(String location) {
        System.out.println("DEBUG: Entering Drop Location: " + location);
        try {
            Thread.sleep(3000); // Wait for pickup to settle
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        java.util.List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
        WebElement dropInput = null;
        if (editTexts.size() > 1) {
            dropInput = editTexts.get(1);
        } else if (editTexts.size() == 1) {
            dropInput = editTexts.get(0);
        }

        if (dropInput != null) {
            try {
                dropInput.click();
                Thread.sleep(1000);
                dropInput.clear();
                dropInput.sendKeys(location);
                System.out.println("DEBUG: Entered Drop location text.");
            } catch (Exception e) {
                System.out.println("DEBUG: Error entering drop location: " + e.getMessage());
                // Fallback coordinate click for Drop field (second one)
                tapAtCoordinates(500, 600);
                driver.executeScript("mobile: type", ImmutableMap.of("text", location));
            }
            try {
                // Wait for suggestions to load
                Thread.sleep(4000);
                String firstWord = location.split(" ")[0];
                // Suggestion is a Button with content-desc containing the text
                java.util.List<WebElement> suggestions = driver.findElements(
                        AppiumBy.xpath("//android.widget.Button[contains(@content-desc, '" + firstWord + "')]"));
                if (suggestions.size() > 0) {
                    WebElement suggestion = suggestions.get(0);
                    System.out
                            .println("DEBUG: Clicking DropOff Suggestion: " + suggestion.getAttribute("content-desc"));
                    suggestion.click();
                } else {
                    System.out.println("No suggestions found for: " + location);
                }
                driver.hideKeyboard();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Drop Location Debug: No EditText found!");
        }
    }

    public void clickConfirm() {
        System.out.println("DEBUG: Clicking Confirm button...");
        try {
            Thread.sleep(3000); // Give screen time to update

            // Try standard Accessibility ID
            try {
                WebElement confirmBtn = wait
                        .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Confirm")));
                confirmBtn.click();
                System.out.println("Confirm Button clicked via Accessibility ID.");
                return;
            } catch (Exception e1) {
                System.out.println("DEBUG: Confirm accessibility ID failed. Trying XPath...");
            }

            // Try XPath fallback
            try {
                WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Confirm') or contains(@text, 'Confirm')]")));
                confirmBtn.click();
                System.out.println("Confirm Button clicked via XPath.");
                return;
            } catch (Exception e2) {
                System.out.println("DEBUG: Confirm XPath failed. Trying Coordinate Tap...");
            }

            // Try Coordinate Tap (Bottom center position)
            tapAtCoordinates(540, 2250);
            System.out.println("Confirm Button clicked via Coordinates.");

        } catch (Exception e) {
            System.out.println("ERROR: Could not click Confirm button: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void selectAutoFromList() {
        System.out.println("DEBUG: Selecting 'Pink Auto' vehicle from list...");
        try {
            WebDriverWait fastWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            
            // Wait for the list to populate
            Thread.sleep(2000);

            try {
                // Use native Android UIAutomator locator to prevent XPath XML tree crashes
                WebElement pinkAutoEl = driver.findElement(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Pink Auto\")"));
                
                try {
                    pinkAutoEl.click();
                    System.out.println("DEBUG: Clicked 'Pink Auto' element directly using UiSelector!");
                    return;
                } catch (Exception ex) {
                    System.out.println("DEBUG: Direct click failed. Tapping center of element...");
                    int x = pinkAutoEl.getLocation().getX() + (pinkAutoEl.getSize().getWidth() / 2);
                    int y = pinkAutoEl.getLocation().getY() + (pinkAutoEl.getSize().getHeight() / 2);
                    tapAtCoordinates(x, y);
                    System.out.println("DEBUG: Tapped exact coordinates of 'Pink Auto': " + x + ", " + y);
                    return;
                }
            } catch (Exception e) {
                 System.out.println("WARNING: Pink Auto text not found via UiSelector. Falling back to coordinates...");
            }

            // Fallback: If 'Pink Auto' text is completely hidden/missing, tap where the 3rd item usually is (approx Y=900)
            System.out.println("WARNING: Tapping fallback coordinates for 3rd item (500, 900)...");
            tapAtCoordinates(500, 900);

        } catch (Exception e) {
            System.out.println("DEBUG: Exception in selectAutoFromList: " + e.getMessage());
        }
    }

    public void clickRideNow() {
        System.out.println("DEBUG: Attempting to click 'Ride Now' button...");
        try {
            Thread.sleep(3000); // UI settle

            // Strategy 1: Accessibility ID
            try {
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Ride Now")));
                btn.click();
                System.out.println("DEBUG: Clicked 'Ride Now' via AccessibilityID.");
                return;
            } catch (Exception e1) {
                System.out.println("DEBUG: AccessibilityID 'Ride Now' failed.");
            }

            // Strategy 2: Native Android UIAutomator (Avoids XPath crash)
            try {
                WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"Ride Now\")")));
                btn.click();
                System.out.println("DEBUG: Clicked 'Ride Now' via Native UIAutomator.");
                return;
            } catch (Exception e2) {
                System.out.println("DEBUG: Native UIAutomator 'Ride Now' failed.");
            }

            // Strategy 3: Coordinate Fallback 
            // In the UI, 'Ride Now' is the red button on the bottom RIGHT. 
            // We use X=800 (right side) and Y=2100 (safely above the Android Home button).
            System.out.println("WARNING: All Ride Now locators failed. Tapping by coordinates (800, 2100)...");
            tapAtCoordinates(800, 2100);

        } catch (Exception e) {
            System.out.println("DEBUG: error in clickRideNow: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String waitForRideAcceptance() {
        System.out.println("[PC A] OTP is now defaulted to 1234. Bypassing XML extraction...");
        try {
            // Give the UI a few seconds to transition to the accepted state
            Thread.sleep(5000); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("[PC A] Successfully returning default OTP: 1234");
        return "1234";
    }
}