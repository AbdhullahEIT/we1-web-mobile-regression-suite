package org.we1Customer.pageObjects.android;

import java.util.List;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.we1Customer.utils.AndroidActions;

import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class DriverPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- Update Popup Elements ----------

    @AndroidFindBy(xpath = "//*[contains(@text, 'New update is available')]")
    private WebElement updatePopup;

    @AndroidFindBy(accessibility = "Skip")
    private WebElement skipButton;

    @AndroidFindBy(xpath = "//android.widget.Button[@text='Update'] | //android.widget.Button[@content-desc='Update'] | //*[contains(@text, 'Update')]")
    private WebElement updateButton;

    // ---------- ACTIONS ----------

    public void handleUpdatePopup() {
        System.out.println("DEBUG: Handling Driver App Launch Screens...");
        try {
            // 0. Dynamic: Click "Agree" button if it appears (privacy/terms consent)
            // Uses findElements() — no exception if not present, instantly skips.
            try {
                List<WebElement> agreeBtns = driver.findElements(
                        AppiumBy.xpath("//*[@content-desc='Agree' or @text='Agree']"));
                if (agreeBtns.size() > 0) {
                    agreeBtns.get(0).click();
                    System.out.println("DEBUG: [Driver] Agree button found and clicked.");
                    Thread.sleep(100);
                } else {
                    System.out.println("DEBUG: [Driver] No Agree button — continuing.");
                }
            } catch (Exception e) {
                System.out.println("DEBUG: [Driver] Agree check skipped: " + e.getMessage());
            }

            // 1. Check for Intro Skip Button first
            if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
                System.out.println("DEBUG: Intro 'Skip' button found. Clicking it...");
                skipButton.click();
                Thread.sleep(2000);
            }

            // 2. Check for Update Popup
            if (driver.findElements(
                    AppiumBy.xpath("//*[contains(@text, 'New update is available')]")).size() > 0) {
                System.out.println("DEBUG: Update Popup detected! Dismissing with Back button...");
                driver.navigate().back();
                Thread.sleep(2000);
            } else {
                System.out.println("DEBUG: No Update Popup found.");
            }

            // 3. Handle Location Permission if it appears
            try {
                List<WebElement> allowBtns = driver.findElements(AppiumBy.xpath(
                        "//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_foreground_only_button']"));
                if (allowBtns.size() > 0) {
                    allowBtns.get(0).click();
                    System.out.println("DEBUG: Location permission granted for Driver App.");
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
                // Ignore
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error handling launch screens: " + e.getMessage());
        }
    }

    /**
     * Verify the Driver App home screen is displayed.
     * Checks for "Driver App" title, "Today's Order", and "Offline" text.
     */
    public boolean verifyDriverHomeScreen() {
        System.out.println("DEBUG: Verifying Driver App Home Screen...");
        try {
            Thread.sleep(3000); // Wait for screen to fully load

            // Check for "Driver App" title
            List<WebElement> driverAppTitle = driver.findElements(
                    AppiumBy.xpath("//*[contains(@content-desc, 'Driver App') or contains(@text, 'Driver App')]"));
            if (driverAppTitle.size() > 0) {
                System.out.println("Driver App home screen VERIFIED — 'Driver App' title found.");
                return true;
            }

            // Fallback: Check for "Today's Order" or "Offline" text
            List<WebElement> todaysOrder = driver.findElements(
                    AppiumBy.xpath(
                            "//*[contains(@content-desc, \"Today's Order\") or contains(@text, \"Today's Order\")]"));
            List<WebElement> offlineText = driver.findElements(
                    AppiumBy.xpath("//*[contains(@content-desc, 'Offline') or contains(@text, 'Offline')]"));

            if (todaysOrder.size() > 0 || offlineText.size() > 0) {
                System.out.println("Driver App home screen VERIFIED — Dashboard elements found.");
                return true;
            }

            System.out.println("DEBUG: Driver App home screen NOT verified. Could not find expected elements.");
            return false;
        } catch (Exception e) {
            System.out.println("DEBUG: Error verifying driver home screen: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if the driver is currently in an active ride state (e.g. 'On My Way',
     * 'Arrived').
     * If so, attempts to cancel/finish to reach the Home Screen.
     */
    public void checkAndClearActiveRide() {
        System.out.println("DEBUG: Checking for stuck active rides...");
        try {
            Thread.sleep(3000);
            // Look for indicators of an active ride
            java.util.List<WebElement> activeRideIndicators = driver.findElements(AppiumBy.xpath(
                    "//*[contains(@content-desc, 'Way to Pickup') or contains(@text, 'Way to Pickup') " +
                            "or contains(@content-desc, 'Arrived') or contains(@text, 'Arrived') " +
                            "or contains(@content-desc, 'Start Ride') or contains(@text, 'Start Ride')]"));

            if (activeRideIndicators.size() > 0) {
                System.out.println("WARNING: Driver is STUCK in an active ride state! Clearing...");
                // Strategy: Click 'Show menu' and look for 'Cancel' or just try to Complete
                java.util.List<WebElement> menuBtn = driver.findElements(AppiumBy.accessibilityId("Show menu"));
                if (menuBtn.size() > 0) {
                    menuBtn.get(0).click();
                    Thread.sleep(2000);
                    // Look for 'Cancel' or 'Reject' in the menu
                    java.util.List<WebElement> cancelBtn = driver.findElements(AppiumBy.xpath(
                            "//*[contains(@content-desc, 'Cancel') or contains(@text, 'Cancel') " +
                                    "or contains(@content-desc, 'Reject') or contains(@text, 'Reject')]"));
                    if (cancelBtn.size() > 0) {
                        cancelBtn.get(0).click();
                        System.out.println("DEBUG: Clicked Cancel/Reject in menu.");
                    } else {
                        System.out.println("DEBUG: 'Cancel' not in menu. Closing menu.");
                        driver.navigate().back(); // Close menu
                    }
                } else {
                    // Try hitting the 'X' button on the map (Coordinate fallback 480, 1600 approx)
                    System.out.println("DEBUG: No menu found. Trying to tap 'X' icon...");
                    java.util.List<WebElement> cancelBtn = driver.findElements(AppiumBy.xpath(
                            "//*[contains(@content-desc, 'Cancel') or contains(@text, 'Cancel')]"));
                    if (cancelBtn.size() > 0) {
                        cancelBtn.get(0).click();
                    } else {
                        tapAtCoordinates(540, 1600);
                    }
                }

                Thread.sleep(3000);
                handleCancelBookingDialog();
                Thread.sleep(3000);
            } else {
                System.out.println("DEBUG: No stuck active rides detected.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error clearing active ride: " + e.getMessage());
        }
    }

    public void handleCancelBookingDialog() {
        System.out.println("DEBUG: Handling 'Cancel Booking' dialog...");
        try {
            // Check if Cancel Booking dialog is present
            java.util.List<WebElement> dialogTitles = driver.findElements(AppiumBy
                    .xpath("//*[contains(@text, 'Cancel Booking') or contains(@content-desc, 'Cancel Booking')]"));
            if (dialogTitles.isEmpty()) {
                System.out.println("DEBUG: No Cancel Booking dialog found.");
                return; // Nothing to handle
            }

            // Fill 'Reason'
            java.util.List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
            if (editTexts.size() > 0) {
                editTexts.get(0).click();
                editTexts.get(0).sendKeys("Test cancellation");
                driver.hideKeyboard();
                System.out.println("DEBUG: Entered reason via locator.");
            } else {
                // Fallback coordinate for Reason field
                tapAtCoordinates(500, 1600);
                driver.executeScript("mobile: type", ImmutableMap.of("text", "Test cancellation"));
                System.out.println("DEBUG: Entered reason via coordinates.");
            }
            Thread.sleep(1000);

            // Click 'Submit' (Red button)
            java.util.List<WebElement> submitBtns = driver.findElements(
                    AppiumBy.xpath("//*[contains(@text, 'Submit') or contains(@content-desc, 'Submit')]"));
            if (submitBtns.size() > 0) {
                submitBtns.get(0).click();
                System.out.println("DEBUG: Clicked Submit via locator.");
            } else {
                // Fallback coordinate for Submit button (right side red button)
                tapAtCoordinates(750, 1900);
                System.out.println("DEBUG: Clicked Submit via coordinates.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error handling Cancel Booking dialog: " + e.getMessage());
        }
    }

    public void cancelRideEnRoute() {
        System.out.println("DEBUG: Attempting to cancel ride from En Route screen...");
        try {
            // Click the 'X' button
            java.util.List<WebElement> cancelBtn = driver.findElements(AppiumBy.xpath(
                    "//*[contains(@content-desc, 'Cancel') or contains(@text, 'Cancel')]"));
            if (cancelBtn.size() > 0) {
                cancelBtn.get(0).click();
            } else {
                tapAtCoordinates(540, 1600);
            }
            Thread.sleep(3000);
            handleCancelBookingDialog();
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("DEBUG: Error cancelling ride En Route: " + e.getMessage());
        }
    }

    /**
     * Click the Offline toggle button to switch the driver to Online (green).
     * Uses ADB tap at coordinates (980, 2043) as provided by user.
     */
    public void clickGoOnline() {
        System.out.println("DEBUG: Clicking Go Online using coordinates...");

        try {
            Thread.sleep(3000);

            tapAtCoordinates(980, 2043); // Your X,Y coordinates

            Thread.sleep(5000);
            System.out.println("Tapped Go Online successfully.");

        } catch (Exception e) {
            System.out.println("ERROR while tapping Go Online: " + e.getMessage());
        }
    }

    /**
     * Select the 'Auto' service category on the Driver home screen.
     * Based on screenshot, it's a card/icon with the text 'Auto'.
     */
    public void selectAutoService() {
        System.out.println("DEBUG: Attempting to select 'Auto' service category...");
        try {
            Thread.sleep(2000);

            // Strategy 1: Find by Accessibility ID or Text
            try {
                WebElement autoService = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Auto') or contains(@text, 'Auto')]")));
                autoService.click();
                System.out.println("DEBUG: Selected 'Auto' service via locator.");
                Thread.sleep(2000);
                return;
            } catch (Exception e1) {
                System.out.println("DEBUG: 'Auto' service locator failed, trying coordinate tap (850, 2300)...");
            }

            // Strategy 2: Coordinate tap as fallback
            tapAtCoordinates(850, 2300);
            Thread.sleep(2000);

        } catch (Exception e) {
            System.out.println("DEBUG: Error selecting Auto service: " + e.getMessage());
        }
    }

    public void acceptRide() {
        System.out.println("DEBUG: Waiting for ride request in Driver App to appear...");
        try {
            // Wait up to 60 seconds for the ride request popup to appear
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(60));
            try {
                System.out.println("DEBUG: Using explicit wait for Accept button to become visible and clickable...");
                rideWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@text, 'Accept') or contains(@content-desc, 'Accept') or contains(@text, 'Reject') or contains(@content-desc, 'Reject')]")));
                System.out.println("DEBUG: Ride request popup is fully visible and clickable!");
            } catch (Exception e) {
                System.out.println("DEBUG: Could not explicitly detect popup via locators. Pausing before tap...");
            }

            // Use the exact coordinates you provided for the Accept button
            System.out.println("DEBUG: Tapping 'Accept' button at coordinates (779, 2179)...");
            tapAtCoordinates(779, 2179);

            System.out.println("DEBUG: Checking if ride was successfully accepted...");
            try {
                WebDriverWait postAcceptWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
                postAcceptWait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Arrived') or contains(@text, 'Arrived') or contains(@content-desc, 'Way to') or contains(@text, 'Way to')]")));
                System.out.println("DEBUG: Ride successfully accepted! Post-accept screen is visible.");
            } catch (Exception e) {
                System.out.println("DEBUG: Could not explicitly verify post-accept screen. Proceeding with caution...");
            }
            
            Thread.sleep(2000); // Small buffer before the next step
        } catch (Exception e) {
            System.out.println("DEBUG: Error during ride acceptance: " + e.getMessage());
        }
    }

    public void rejectRide() {
        System.out.println("DEBUG: Looking for ride request in Driver App to REJECT...");

        try {
            // Wait for the ride request to appear (generous timeout)
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(30));

            // Try multiple strategies to find and click the Reject button
            WebElement rejectButton = null;

            // Strategy 1: Look for "Reject" accessibility ID
            try {
                rejectButton = rideWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Reject")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'Reject' accessibilityId not found, trying other locators...");
            }

            // Strategy 2: Look for button with text "Reject"
            if (rejectButton == null) {
                try {
                    rejectButton = rideWait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@text, 'Reject') or contains(@content-desc, 'Reject')]")));
                } catch (Exception e) {
                    System.out.println("DEBUG: 'Reject' text/content-desc not found...");
                }
            }

            if (rejectButton != null) {
                rejectButton.click();
                System.out.println("DEBUG: Ride REJECTED by Driver!");
                Thread.sleep(3000); // Wait for ride to be dismissed
            } else {
                System.out.println("DEBUG: Could not find Reject button. Dumping page source:");
                System.out.println(driver.getPageSource());
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error during ride rejection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ─── POST ACCEPTANCE ────────────────────────────────────────────────────────

    public void clickArrived() {
        System.out.println("DEBUG: Looking for 'Arrived' button...");
        try {
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(60));
            // Usually need a brief wait for map to load after acceptance
            Thread.sleep(5000);

            WebElement arrivedBtn = null;
            try {
                arrivedBtn = rideWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[starts-with(@content-desc, 'Arrived') or starts-with(@text, 'Arrived')]")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'Arrived' text/desc not found. Trying coordinate click.");
            }

            if (arrivedBtn != null) {
                arrivedBtn.click();
                System.out.println("DEBUG: Clicked 'Arrived' via locator.");
            } else {
                // Fallback coordinates based on the screenshot: The big red button at the
                // bottom center
                System.out.println("DEBUG: Clicking 'Arrived' via coordinates (540, 2200).");
                tapAtCoordinates(540, 2200);
            }
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("DEBUG: Error in clickArrived: " + e.getMessage());
        }
    }

    public void confirmArrivedYes() {
        System.out.println("DEBUG: Looking for 'Yes' confirmation button...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(10));
            WebElement yesBtn = null;
            try {
                yesBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[starts-with(@content-desc, 'Yes') or starts-with(@text, 'Yes')]")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'Yes' text/desc not found. Trying coordinate click.");
            }

            if (yesBtn != null) {
                yesBtn.click();
                System.out.println("DEBUG: Clicked 'Yes' to confirm arrival via locator.");
            } else {
                // Fallback coordinates based on the screenshot: The red 'Yes' button on the
                // right
                System.out.println("DEBUG: Clicking 'Yes' via coordinates (800, 2200).");
                tapAtCoordinates(800, 2200);
            }
            Thread.sleep(3000); // Wait for OTP screen to appear
        } catch (Exception e) {
            System.out.println("DEBUG: Error in confirmArrivedYes: " + e.getMessage());
        }
    }

    public void clickStartRide() {
        System.out.println("DEBUG: Looking for 'Start Ride' button...");
        try {
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(30));
            try {
                rideWait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath(
                                "//*[starts-with(@content-desc, 'Start Ride') or starts-with(@text, 'Start Ride')]")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'Start Ride' text/desc not explicitly found. Proceeding to coordinate click.");
            }

            // Fallback to exact coordinates provided (517, 2154)
            System.out.println("DEBUG: Clicking 'Start Ride' via exact coordinates (517, 2154).");
            tapAtCoordinates(517, 2154);
            
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("DEBUG: Error in clickStartRide: " + e.getMessage());
        }
    }

    public void clickEndRide() {
        System.out.println("DEBUG: Looking for 'End Ride' / 'Complete' button...");
        try {
            WebDriverWait rideWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(60));
            // Usually need a brief wait after starting the ride before ending it
            Thread.sleep(3000);

            WebElement endBtn = null;
            try {
                endBtn = rideWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, 'End Ride') or contains(@text, 'End Ride') or contains(@content-desc, 'Complete') or contains(@text, 'Complete') or contains(@content-desc, 'Finish') or contains(@text, 'Finish') or contains(@content-desc, 'Drop') or contains(@text, 'Drop')]")));
            } catch (Exception e) {
                System.out.println("DEBUG: 'End Ride' text/desc not found. Trying coordinate click.");
            }

            if (endBtn != null) {
                endBtn.click();
                System.out.println("DEBUG: Clicked 'End Ride' via locator.");
            } else {
                System.out.println("DEBUG: Clicking 'End Ride' via coordinates (540, 2200).");
                tapAtCoordinates(540, 2200);
            }
            Thread.sleep(5000); // Wait for payment screen
        } catch (Exception e) {
            System.out.println("DEBUG: Error in clickEndRide: " + e.getMessage());
        }
    }

    public void clickCollectPayment() {
        System.out.println("DEBUG: Looking for 'Collect Cash' or 'Done' or Payment confirmation...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            WebElement paymentBtn = null;

            try {
                // Typical texts: "Collect Cash", "Done", "Cash Collected", "Rate", "Confirm",
                // "Submit"
                paymentBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[contains(@content-desc, 'Collect') or contains(@text, 'Collect') or contains(@content-desc, 'Cash') or contains(@text, 'Cash') or contains(@content-desc, 'Done') or contains(@text, 'Done') or contains(@content-desc, 'Submit') or contains(@text, 'Submit')]")));
            } catch (Exception e) {
                System.out.println("DEBUG: Payment/Done text/desc not found. Trying coordinate click.");
            }

            if (paymentBtn != null) {
                paymentBtn.click();
                System.out.println("DEBUG: Clicked payment/done via locator.");
            } else {
                System.out.println("DEBUG: Clicking Payment/Done via coordinates (540, 2200).");
                tapAtCoordinates(540, 2200);
            }
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("DEBUG: Error in clickCollectPayment: " + e.getMessage());
        }
    }

    public void giveRatingAndSubmit() {
        System.out.println("DEBUG: Looking for driver rating popup...");
        try {
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            // Wait for the popup to appear
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.xpath("//*[contains(@text, 'Send feedback') or contains(@content-desc, 'Send feedback') or contains(@text, 'Rate Us') or contains(@content-desc, 'Rate Us')]")));
            
            System.out.println("DEBUG: Giving 3-star rating...");
            try {
                // Attempt to click 3rd star via UiSelector
                WebElement thirdStar = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(10)")));
                thirdStar.click();
                System.out.println("DEBUG: Clicked 3-star rating via UiSelector.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Failed to tap 3rd star via UiSelector, trying fallback coordinates (280, 1660).");
                tapAtCoordinates(280, 1660); // Adjusted for left-aligned stars based on screenshot
            }
            Thread.sleep(1000);

            System.out.println("DEBUG: Clicking Submit for driver rating...");
            WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//*[contains(@text, 'Submit') or contains(@content-desc, 'Submit')]")));
            submitBtn.click();
            Thread.sleep(2000);

            System.out.println("DEBUG: Clicking Submit for driver rating a second time...");
            try {
                WebElement submitBtn2 = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath("//*[contains(@text, 'Submit') or contains(@content-desc, 'Submit')]")));
                submitBtn2.click();
                Thread.sleep(3000);
            } catch (Exception ex) {
                System.out.println("DEBUG: Second Submit button not found or already submitted.");
            }

            System.out.println("DEBUG: Driver rating submitted.");

        } catch (Exception e) {
            System.out.println("DEBUG: Error in giveRatingAndSubmit: " + e.getMessage());
        }
    }

    private void pressKeyForDigit(char c) {
        if (Character.isDigit(c)) {
            driver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(
                    io.appium.java_client.android.nativekey.AndroidKey.valueOf("DIGIT_" + c)));
        }
    }

    public void enterOTP(String otp) {
        System.out.println("DEBUG: Entering OTP in Driver App: " + otp);

        try {
            // STEP 0: Explicitly wait for the OTP modal to appear
            System.out.println("DEBUG: Waiting for the OTP popup screen to appear...");
            WebDriverWait startWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            try {
                startWait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath("//*[contains(@text, 'OTP') or contains(@content-desc, 'OTP')]")));
                System.out.println("DEBUG: Verified! OTP popup is ready.");
            } catch (Exception waitEx) {
                System.out.println("DEBUG: Wait for OTP text timed out. Assuming it's already there and proceeding...");
            }
            Thread.sleep(2000); // Wait for the modal slide-up animation to completely settle

            // STEP 1: Tap to focus
            System.out.println("DEBUG: Tapping first OTP square at exact coordinates (109, 1885) to set focus...");
            tapAtCoordinates(109, 1885);
            Thread.sleep(1500); // Give the software keyboard a solid 1.5 seconds to appear

            // STEP 2: Use Appium's mobile: shell to execute raw ADB text injection REMOTELY on PC B
            System.out.println("DEBUG: Executing universal remote shell injection for OTP...");
            try {
                // This bypasses the Appium/Java element constraints entirely and forces Android OS to type!
                driver.executeScript("mobile: shell", com.google.common.collect.ImmutableMap.of(
                    "command", "input",
                    "args", java.util.Arrays.asList("text", otp)
                ));
                System.out.println("DEBUG: Successfully injected OTP natively via remote adb shell!");
            } catch (Exception execEx) {
                System.out.println("DEBUG: mobile: shell failed, trying fallback mobile: type... " + execEx.getMessage());
                try {
                    driver.executeScript("mobile: type", com.google.common.collect.ImmutableMap.of("text", otp));
                    System.out.println("DEBUG: Successfully injected OTP natively via mobile: type!");
                } catch (Exception typeEx) {
                    System.out.println("DEBUG: mobile: type failed. Falling back to pure AndroidKeys...");
                    for (char c : otp.toCharArray()) {
                        pressKeyForDigit(c);
                        Thread.sleep(200);
                    }
                }
            }

            Thread.sleep(2000); // Pause for UI to register the input

            // STEP 3: Click 'Start' or 'Confirm'
            java.util.List<WebElement> startBtns = driver.findElements(AppiumBy.xpath(
                    "//*[contains(@text, 'Start') or contains(@content-desc, 'Start') or contains(@text, 'Confirm') or contains(@content-desc, 'Confirm')]"));

            if (!startBtns.isEmpty()) {
                startBtns.get(0).click();
                System.out.println("DEBUG: Clicked Start/Confirm OTP button");
            } else {
                System.out.println("DEBUG: No Start button found! Assuming auto verification.");
                // As a fallback, tap where the start button usually is (540, 2150)
                tapAtCoordinates(540, 2150);
            }

            Thread.sleep(3000);

            // STEP 4: Finish button (if it exists)
            java.util.List<WebElement> finishBtns = driver.findElements(AppiumBy.xpath(
                    "//*[contains(@text, 'Finish') or contains(@content-desc, 'Finish')]"));

            if (!finishBtns.isEmpty()) {
                finishBtns.get(0).click();
                System.out.println("DEBUG: Clicked Finish button");
                Thread.sleep(2000);
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Error entering OTP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Clicks the Profile tab in the Driver app bottom navigation.
     * content-desc = "Profile\nTab 5 of 5" (same structure as user app)
     */
    public void clickProfileTab() {
        System.out.println("DEBUG: [Driver] Clicking Profile tab...");
        try {
            WebElement profileTab = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Profile\nTab 5 of 5\"]")));
            profileTab.click();
            System.out.println("DEBUG: [Driver] Profile tab clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Profile tab click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Profile tab: " + e.getMessage());
        }
    }

    /**
     * Clicks 'Manage Account' from the Driver Profile Details screen.
     * content-desc = "Manage Account"
     */
    public void clickManageAccount() {
        System.out.println("DEBUG: [Driver] Clicking Manage Account...");
        try {
            WebElement el = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Manage Account\"]")));
            el.click();
            System.out.println("DEBUG: [Driver] Manage Account clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Manage Account click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Manage Account: " + e.getMessage());
        }
    }

    /**
     * Clicks the 'Logout' row from the Manage Account screen.
     * content-desc = "Logout", class = android.view.View
     */
    public void clickLogout() {
        System.out.println("DEBUG: [Driver] Clicking Logout...");
        try {
            WebElement el = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.view.View[@content-desc=\"Logout\"]")));
            el.click();
            System.out.println("DEBUG: [Driver] Logout clicked. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Logout click failed: " + e.getMessage());
            throw new RuntimeException("Could not click Driver Logout: " + e.getMessage());
        }
    }

    /**
     * Confirms Logout on the popup dialog.
     * android.widget.Button with content-desc = "Logout"
     */
    public void confirmLogout() {
        System.out.println("DEBUG: [Driver] Confirming Logout on dialog...");
        try {
            WebElement logoutBtn = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//android.widget.Button[@content-desc=\"Logout\"]")));
            logoutBtn.click();
            System.out.println("DEBUG: [Driver] Logout confirmed. SUCCESS.");
        } catch (Exception e) {
            System.out.println("DEBUG: [Driver] Logout confirm failed: " + e.getMessage());
            throw new RuntimeException("Could not confirm Driver Logout: " + e.getMessage());
        }
    }
}
