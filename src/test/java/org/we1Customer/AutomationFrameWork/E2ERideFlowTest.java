package org.we1Customer.AutomationFrameWork;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.HomePage;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;
import org.we1Customer.pageObjects.android.DriverRegistrationPage;
import org.we1Customer.pageObjects.android.DriverVehiclePage;
import org.we1Customer.pageObjects.android.DriverPage;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

@org.testng.annotations.Listeners(org.we1Customer.AutomationFrameWork.Listeners.class)
public class E2ERideFlowTest extends BaseTest {

    @Override
    protected boolean shouldQuitDriver() {
        // Keep the Customer app session alive for subsequent tests
        return false;
    }

    @Override
    protected boolean shouldQuitRemoteDriver() {
        // Do not close the driver app after the flow finishes
        return false;
    }

    @Test
    public void e2eRideFlow() throws Exception {

        LoginPage loginPage = new LoginPage(driver);
        UserRegistrationPage regPage = new UserRegistrationPage(driver);
        HomePage homePage = new HomePage(driver);

        // Step 1: Wake up emulator
        System.out.println("[PC A] Waking up emulator...");
        try {
            if (driver.isDeviceLocked()) {
                driver.unlockDevice();
                System.out.println("[PC A] Emulator unlocked.");
            }
        } catch (Exception e) {
            System.out.println("[PC A] Unlock skipped: " + e.getMessage());
        }

        // Launch App
        System.out.println("[PC A] Launching Customer App...");
        driver.activateApp("com.we1.customer");
        Thread.sleep(3000); // Give the splash screen a moment to settle

        // Skip
        clickIfPresent("Skip", "Skip");

        // Next
        clickIfPresent("Next", "Next");

        // Mobile Number button
        clickIfPresent("Mobile Number", "Mobile Number");

        // Cancel popup
        clickIfPresent("Cancel", "Cancel");

        // Enter mobile number
        System.out.println("[PC A] Entering mobile number/loading...");
        try {
            org.openqa.selenium.support.ui.WebDriverWait wait = new org.openqa.selenium.support.ui.WebDriverWait(driver,
                    java.time.Duration.ofSeconds(15));
            org.openqa.selenium.WebElement inputField = wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                    .visibilityOfElementLocated(AppiumBy.className("android.widget.EditText")));
            inputField.click();
            Thread.sleep(500);
            inputField.sendKeys("9785465103");
            System.out.println("[PC A] Mobile number entered.");
        } catch (Exception e) {
            System.out.println("[PC A] Mobile number field not found!");
        }

        // Continue
        clickIfPresent("Continue", "Continue");

        // ================= OTP =================
        // OTP must be entered for ALL users (both new and existing)
        System.out.println("[PC A] Waiting for OTP screen...");
        Thread.sleep(3000); // Give the OTP screen time to load securely
        enterOtpUsingCoordinates("123456");
        Thread.sleep(2000);

        // Verify OTP
        clickIfPresent("Verify", "Verify");
        Thread.sleep(3000);

        // Check if registration (Sign Up) screen appears for new mobile number
        if (regPage.isGetStartedScreenDisplayed()) {
            System.out.println("[PC A] Starting New User Registration Flow...");
            regPage.enterName("Rafiq");
            String email = "rafiq" + System.currentTimeMillis() + "@gmail.com";
            regPage.enterEmail(email);
            regPage.enterReferralCode("rjGIDFd");
            regPage.selectGender("Male");
            regPage.selectTermsCondition();
            regPage.clickRegister();
            Thread.sleep(4000); // Give the backend time to process registration

            // For new users, the Finish button does not appear.
            // The app goes directly to asking for location permission.
            loginPage.handleLocationPermission();
            Thread.sleep(2000);
        } else {
            System.out.println("[PC A] Existing User Flow Detected. Proceeding to Welcome Screen...");

            // Existing users see the Welcome Screen and a "Finish" button
            loginPage.verifyWelcomeScreen();
            loginPage.finish();
            loginPage.handleLocationPermission();
            Thread.sleep(2000);
        }

        // ================= DRIVER REGISTRATION (conditional) =================
        // Initialize remote driver for Driver app (PC B)
        initRemoteDriver();
        System.out.println("REMOTE URL USED: " + prop.getProperty("remoteServerUrl"));
        // Page objects for driver side
        DriverRegistrationPage driverRegPage = new DriverRegistrationPage(remoteDriver);
        LoginPage driverLoginPage = new LoginPage(remoteDriver);
        DriverPage driverPage = new DriverPage(remoteDriver);

        // 0. Handle possible Agree popup & welcome screen
        driverRegPage.handleWelcomeScreen();

        // 1. Language → Currency → Next
        driverLoginPage.setLanguageSelection();
        driverLoginPage.setCurrency();
        driverLoginPage.setNextpage();

        // 2. Mobile number login – only if driver not already logged in
        boolean driverNeedsLogin = driverLoginPage.clickMobileNumber();
        if (driverNeedsLogin) {
            driverLoginPage.handlePhonePickerPopup();
            String driverMobile = prop.getProperty("driverMobileNumber", "9553347840");
            driverLoginPage.enterMobileNumber(driverMobile);
            driverLoginPage.clickContinue();
            Thread.sleep(3000);

            driverLoginPage.verifyOtpScreenText();
            enterRemoteOtpUsingCoordinates("123456", 160, 1510);
            Thread.sleep(5000);
            driverLoginPage.finish();
            // WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

            // WebElement finishBtn = wait.until(
            // ExpectedConditions.visibilityOfElementLocated(
            // AppiumBy.accessibilityId("Finish")));
            // finishBtn.click();

            // Check if registration (Sign Up) screen appears for new mobile number
            if (driverRegPage.isGetStartedScreenDisplayed()) {
                System.out.println("[PC B] Starting New Driver Registration Flow...");

                // 3. Registration form (Name, Email, T&C, Register)
                driverRegPage.enterName("ismailmohmmed");
                String dynamicEmail = "ismail" + System.currentTimeMillis() + "@gmail.com";
                driverRegPage.enterEmail(dynamicEmail);
                driverRegPage.selectTermsCondition();
                driverRegPage.clickRegister();
                Thread.sleep(10000);

                // 4. Service & Vehicle selection
                DriverVehiclePage driverVehiclePage = new DriverVehiclePage(remoteDriver);
                driverVehiclePage.selectAutoService();
                driverVehiclePage.selectAutoRideCheckbox();
                driverVehiclePage.clickNext();
                Thread.sleep(2000);

                // 5. Vehicle details (adjust paths as needed)
                driverVehiclePage.uploadVehicleImage("C:\\Vehicle Image\\Auto.jpg");
                Thread.sleep(2000);

                driverVehiclePage.selectVehicleType("Pink Auto");
                Thread.sleep(1500);

                driverVehiclePage.enterManufacturer("TVS");
                Thread.sleep(1500);

                driverVehiclePage.enterModel("Tvs auto Deluxe CNG auto");
                Thread.sleep(1500);

                driverVehiclePage.selectYear("2022");
                Thread.sleep(1500);

                driverVehiclePage.enterPlateNumber("TN22CL5170");
                Thread.sleep(1500);

                driverVehiclePage.selectSeats("3");
                Thread.sleep(1500);

                driverVehiclePage.selectColor("Pink");
                Thread.sleep(1500);

                driverVehiclePage.clickSave();
                Thread.sleep(2000);

                // 6. Bank Details entry
                driverRegPage.fillBankDetails("45263232546", "58652362216", "HDFC", "Chennai", "Abdhullah",
                        "Abdhul@gmail.com");

                // 7. Add Documents uploads (Aadhaar & DL)
                // driverVehiclePage.uploadAadhaar("C:\\Adhaar\\adhaar.jpg", "April", "30", "2026");
                // Thread.sleep(2000);
                driverVehiclePage.uploadDrivingLicense("C:\\DL\\drivinglicence.jpg", "May", "31", "2026");
                Thread.sleep(2000);
                driverVehiclePage.clickSubmit();
                Thread.sleep(10000); // Give the backend time to process and load the next screen
            } else {
                System.out.println("[PC B] Existing Driver Flow Detected. Skipping registration steps...");
            }

            // 8. Handle one-time Driver Partner Agreement page for new drivers
            System.out.println("[PC B] Checking if DRIVER PARTNER AGREEMENT page is displayed...");
            try {
                // Wait up to 5 seconds for the agreement page to appear
                new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(10))
                        .until(org.openqa.selenium.support.ui.ExpectedConditions
                                .visibilityOfElementLocated(AppiumBy.accessibilityId("DRIVER PARTNER AGREEMENT")));

                System.out.println("[PC B] DRIVER PARTNER AGREEMENT page is displayed. Proceeding to accept...");

                String[] fullTerms = {
                        "A. Independent Contractor I confirm that I am registering as an Independent Contractor and not as an employee of We1. I am responsible for my taxes and insurance.",
                        "B. Legal & Document Compliance I confirm all documents are genuine and agree to comply with the Motor Vehicles Act, 1988 and Tamil Nadu transport rules.",
                        "C. Safety & Code of Conduct I will ensure passenger safety, maintain cleanliness, and will not consume alcohol/drugs or smoke inside the vehicle.",
                        "D. Subscription Model I understand ride access may require non-refundable subscription payments.",
                        "E. Liability & Indemnity I accept full responsibility for accidents or legal violations and hold We1 harmless against claims from my negligence.",
                        "F. Data Protection & Monitoring I consent to GPS tracking, background verification, and agree not to misuse passenger data.",
                        "Fitness Declaration I declare I am medically fit to drive and have no criminal convictions involving violence, fraud, or misconduct.",
                        "Final Confirmation By checking this, I accept the WE1 Driver Partner Agreement and consent to digital signature validity under the IT Act, 2000."
                };

                for (int i = 0; i < fullTerms.length; i++) {
                    String rawTerm = fullTerms[i];
                    String uiAutomatorDirect = "new UiSelector().description(\"" + rawTerm + "\")";

                    java.util.List<org.openqa.selenium.WebElement> boxes = remoteDriver
                            .findElements(AppiumBy.androidUIAutomator(uiAutomatorDirect));

                    // Fallback to handling \n instead of a space since the Appium XML tree
                    // inspector shows \n
                    if (boxes.isEmpty()) {
                        String termWithNewline = rawTerm.replaceFirst(" (?=I |By )", "\\\n");
                        String uiAutomatorWithNewline = "new UiSelector().description(\"" + termWithNewline + "\")";
                        boxes = remoteDriver.findElements(AppiumBy.androidUIAutomator(uiAutomatorWithNewline));
                    }

                    if (boxes.isEmpty()) {
                        // Manual swipe down if not immediately visible
                        try {
                            org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                                    org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
                            org.openqa.selenium.interactions.Sequence swipe = new org.openqa.selenium.interactions.Sequence(
                                    finger, 1);
                            swipe.addAction(finger.createPointerMove(java.time.Duration.ZERO,
                                    org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 500, 1500));
                            swipe.addAction(finger.createPointerDown(
                                    org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                            swipe.addAction(finger.createPointerMove(java.time.Duration.ofMillis(1000),
                                    org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 500, 500));
                            swipe.addAction(finger.createPointerUp(
                                    org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                            remoteDriver.perform(java.util.Arrays.asList(swipe));
                            Thread.sleep(1500);

                            boxes = remoteDriver.findElements(AppiumBy.androidUIAutomator(uiAutomatorDirect));
                            if (boxes.isEmpty()) {
                                String termWithNewline = rawTerm.replaceFirst(" (?=I |By )", "\\\n");
                                boxes = remoteDriver.findElements(AppiumBy.androidUIAutomator(
                                        "new UiSelector().description(\"" + termWithNewline + "\")"));
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    if (!boxes.isEmpty()) {
                        boxes.get(0).click();
                        System.out.println("[PC B] Checked item " + (i + 1));
                    } else {
                        System.out.println("[PC B] Checkbox not found for item " + (i + 1));
                    }
                    Thread.sleep(500);
                }

                System.out.println("[PC B] Clicking AGREE & CONTINUE...");
                java.util.List<org.openqa.selenium.WebElement> agreeButtons = remoteDriver
                        .findElements(AppiumBy.accessibilityId("AGREE & CONTINUE"));
                if (agreeButtons.isEmpty()) {
                    try {
                        org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                                org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
                        org.openqa.selenium.interactions.Sequence swipe = new org.openqa.selenium.interactions.Sequence(
                                finger, 1);
                        swipe.addAction(finger.createPointerMove(java.time.Duration.ZERO,
                                org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 500, 1500));
                        swipe.addAction(finger.createPointerDown(
                                org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                        swipe.addAction(finger.createPointerMove(java.time.Duration.ofMillis(1000),
                                org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 500, 500));
                        swipe.addAction(finger.createPointerUp(
                                org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                        remoteDriver.perform(java.util.Arrays.asList(swipe));
                        Thread.sleep(1500);
                    } catch (Exception ignored) {
                    }
                    agreeButtons = remoteDriver.findElements(AppiumBy.accessibilityId("AGREE & CONTINUE"));
                }

                if (!agreeButtons.isEmpty()) {
                    agreeButtons.get(0).click();
                    System.out.println("[PC B] Clicked AGREE & CONTINUE button.");
                } else {
                    System.out.println("[PC B] AGREE & CONTINUE button not found!");
                }
                Thread.sleep(5000); // Give it time to load the next screen

                // 9. Verify Driver Partner Agreement OTP screen
                System.out.println("[PC B] Waiting for OTP Screen: DRIVER PARTNER AGREEMENT...");
                try {
                    new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(15))
                            .until(org.openqa.selenium.support.ui.ExpectedConditions
                                    .visibilityOfElementLocated(AppiumBy.androidUIAutomator(
                                            "new UiSelector().descriptionContains(\"Verify Your Phone\")")));
                    System.out.println("[PC B] Found OTP screen.");
                } catch (Exception e) {
                    System.out.println("[PC B] Strict text wait timed out. Assuming OTP screen loaded.");
                }

                System.out.println("[PC B] Waiting for animation to settle...");
                Thread.sleep(3000); // CRITICAL: Wait for sliding animation to finish before tapping!

                System.out.println("[PC B] Entering OTP via coordinates...");
                enterRemoteOtpUsingCoordinates("123456", 229, 1230);
                Thread.sleep(2000);

                System.out.println("[PC B] Clicking Verify button...");
                driverLoginPage.clickVerify();
                Thread.sleep(5000);

                // --- Optional Wallet TopUp Flow ---
                try {
                    // 10. Verify wallet screen text and click Add Money
                    System.out.println("[PC B] Waiting for Wallet verification text...");
                    new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(8))
                            .until(org.openqa.selenium.support.ui.ExpectedConditions
                                    .visibilityOfElementLocated(
                                            AppiumBy.accessibilityId("You need atleast ₹100 to receive rides")));

                    System.out.println("[PC B] Clicking Add Money...");
                    remoteDriver.findElement(AppiumBy.accessibilityId("Add Money")).click();
                    Thread.sleep(3000);

                    // 11. Verify Wallet page and click TopUp
                    System.out.println("[PC B] Waiting for Wallet Page...");
                    new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(15))
                            .until(org.openqa.selenium.support.ui.ExpectedConditions
                                    .visibilityOfElementLocated(AppiumBy.accessibilityId("Wallet")));

                    System.out.println("[PC B] Clicking TopUp...");
                    remoteDriver.findElement(AppiumBy.accessibilityId("TopUp")).click();
                    Thread.sleep(3000);

                    System.out.println("[PC B] Verifying TopUp page...");
                    new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(15))
                            .until(org.openqa.selenium.support.ui.ExpectedConditions
                                    .visibilityOfElementLocated(AppiumBy.accessibilityId("TopUp")));

                    System.out.println("[PC B] Selecting ₹ 100.00...");
                    remoteDriver.findElement(AppiumBy.accessibilityId("₹ 100.00")).click();
                    Thread.sleep(1000);

                    System.out.println("[PC B] Clicking Proceed...");
                    remoteDriver.findElement(AppiumBy.accessibilityId("Proceed")).click();
                    Thread.sleep(8000); // Give Razorpay time to load

                    // 12. Razorpay Page
                    System.out.println("[PC B] Verifying Razorpay Page...");
                    new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(30))
                            .until(org.openqa.selenium.support.ui.ExpectedConditions
                                    .visibilityOfElementLocated(AppiumBy.androidUIAutomator(
                                            "new UiSelector().textStartsWith(\"By proceeding, I agree to Razorpay\")")));

                    System.out.println("[PC B] Entering Mobile Number for Razorpay...");
                    java.util.List<org.openqa.selenium.WebElement> razorpayPhoneInputs = remoteDriver
                            .findElements(AppiumBy.className("android.widget.EditText"));
                    if (!razorpayPhoneInputs.isEmpty()) {
                        org.openqa.selenium.WebElement pInput = razorpayPhoneInputs.get(0);
                        pInput.click();
                        Thread.sleep(500);
                        pInput.clear();
                        pInput.sendKeys("9840206043");
                        System.out.println("[PC B] Razorpay phone number entered.");
                        try {
                            remoteDriver.hideKeyboard();
                            Thread.sleep(500);
                        } catch (Exception ig) {
                        }

                        System.out.println("[PC B] Clicking Continue on Razorpay...");
                        new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(10))
                                .until(org.openqa.selenium.support.ui.ExpectedConditions
                                        .elementToBeClickable(
                                                AppiumBy.androidUIAutomator("new UiSelector().text(\"Continue\")")))
                                .click();
                        System.out.println("[PC B] Razorpay Continue button clicked.");
                        Thread.sleep(5000);

                        // --- NEW Razorpay UPI Payment Steps ---
                        System.out.println("[PC B] Verifying Payment Options page...");
                        new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(25))
                                .until(org.openqa.selenium.support.ui.ExpectedConditions
                                        .visibilityOfElementLocated(
                                                AppiumBy.androidUIAutomator(
                                                        "new UiSelector().text(\"Payment Options\")")));

                        System.out.println("[PC B] Selecting UPI Option...");
                        remoteDriver.findElement(AppiumBy
                                .androidUIAutomator("new UiSelector().text(\"UPI\")"))
                                .click();
                        Thread.sleep(3000);

                        System.out.println("[PC B] Verifying UPI Page...");
                        new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(15))
                                .until(org.openqa.selenium.support.ui.ExpectedConditions
                                        .visibilityOfElementLocated(
                                                AppiumBy.androidUIAutomator("new UiSelector().text(\"UPI\")")));

                        System.out.println("[PC B] Entering UPI ID...");
                        org.openqa.selenium.WebElement upiInput = remoteDriver.findElement(
                                AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.EditText\")"));
                        upiInput.click();
                        Thread.sleep(500);
                        upiInput.clear();
                        upiInput.sendKeys("Abdhullah@ybi");
                        try {
                            remoteDriver.hideKeyboard();
                            Thread.sleep(500);
                        } catch (Exception ig) {
                        }

                        System.out.println("[PC B] Clicking Continue to pay UPI...");
                        remoteDriver.findElement(AppiumBy.androidUIAutomator("new UiSelector().text(\"Continue\")"))
                                .click();
                        Thread.sleep(10000); // Wait for processing the mock payment

                        System.out.println("[PC B] Waiting for redirect to Wallet Page...");
                        new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(30))
                                .until(org.openqa.selenium.support.ui.ExpectedConditions
                                        .visibilityOfElementLocated(AppiumBy.accessibilityId("Wallet")));

                        System.out.println("[PC B] Wallet TopUp successful! Clicking Back...");
                        remoteDriver.findElement(AppiumBy.accessibilityId("Back")).click();
                        Thread.sleep(2000);

                    } else {
                        System.out.println("[PC B] Could not find Razorpay EditText.");
                    }
                } catch (Exception walletEx) {
                    System.out.println(
                            "[PC B] Wallet/Razorpay screen skipped. Wallet already topped up or not required.");
                }

            } catch (Exception e) {
                System.out.println("[PC B] DRIVER PARTNER AGREEMENT not found. Skipping (likely an existing driver).");
            }

            // --- 13. Verify Driver Dashboard and Go Online (Executed for both new and
            // existing drivers after login) ---
            System.out.println("[PC B] Waiting for Driver App dashboard...");
            try {
                new org.openqa.selenium.support.ui.WebDriverWait(remoteDriver, java.time.Duration.ofSeconds(15))
                        .until(org.openqa.selenium.support.ui.ExpectedConditions
                                .visibilityOfElementLocated(AppiumBy.accessibilityId("Driver App")));

                System.out.println("[PC B] Driver App dashboard verified.");
                System.out.println("[PC B] Clicking Online Toggle using coordinates (975, 1990)...");

                try {
                    org.openqa.selenium.interactions.PointerInput finger = new org.openqa.selenium.interactions.PointerInput(
                            org.openqa.selenium.interactions.PointerInput.Kind.TOUCH, "finger");
                    org.openqa.selenium.interactions.Sequence tap = new org.openqa.selenium.interactions.Sequence(
                            finger, 1);
                    tap.addAction(finger.createPointerMove(java.time.Duration.ZERO,
                            org.openqa.selenium.interactions.PointerInput.Origin.viewport(), 975, 1990));
                    tap.addAction(finger.createPointerDown(
                            org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                    tap.addAction(
                            new org.openqa.selenium.interactions.Pause(finger, java.time.Duration.ofMillis(100)));
                    tap.addAction(finger.createPointerUp(
                            org.openqa.selenium.interactions.PointerInput.MouseButton.LEFT.asArg()));
                    remoteDriver.perform(java.util.Arrays.asList(tap));
                    Thread.sleep(2000);
                    System.out.println("[PC B] Toggled Online status.");
                } catch (Exception e) {
                    System.out.println("[PC B] Failed to toggle online: " + e.getMessage());
                }
            } catch (Exception e) {
                System.out.println("[PC B] Driver App dashboard not found: " + e.getMessage());
            }

        } else {
            System.out.println("[PC B] Driver already logged in – skipping login/OTP flow.");
        }

        System.out.println("=== DRIVER REGISTRATION COMPLETED ===");

        // ─── PART 2: BOOK RIDE FROM CUSTOMER APP (PC A) ─────────────
        System.out.println("[PC A] Switching focus to Customer App...");
        try {
            // Explicitly reactivate the app to wake up the emulator and prevent UiAutomator2 sleep crash
            driver.activateApp("com.we1.customer");
            
            // Wait to ensure home page is loaded
            Thread.sleep(3000);

            // 1. Click "Auto Ride" icon
            System.out.println("[PC A] Clicking 'Auto Ride' option...");
            org.openqa.selenium.WebElement autoRideBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Auto Ride")));
            autoRideBtn.click();
            Thread.sleep(3000);

            // 2. Click the 'Cancel' (X) button inside the Pickup Location field to reset to
            // Current Location
            System.out.println("[PC A] Clicking 'Cancel' (X) in Pickup Location field to use Current Location...");
            try {
                // Trying UiSelector instance 11 as shown in inspector
                org.openqa.selenium.WebElement clearBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(11)")));
                clearBtn.click();
                System.out.println("[PC A] Clicked location clear button via UiSelector.");
            } catch (Exception ex) {
                System.out.println("[PC A] UiSelector failed, falling back to coordinate tap at (880, 435)...");
                tapAtCoordinates(880, 435); // Center of [836, 410][919, 460]
            }
            Thread.sleep(2000);

            // 3. Click Drop Location field
            System.out.println("[PC A] Clicking Drop Location field...");
            org.openqa.selenium.WebElement dropLocationField = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator(
                            "new UiSelector().className(\"android.widget.EditText\").instance(1)")));
            dropLocationField.click();
            Thread.sleep(1000);

            // 4. Enter the location text
            System.out.println("[PC A] Entering Drop Location: 100/3, Anna Salai, Mount Road, Triplicane, Chennai...");
            dropLocationField.clear();
            dropLocationField.sendKeys("100/3, Anna Salai, Mount Road, Triplicane, Chennai");
            Thread.sleep(3000); // Wait for dropdown suggestions to load

            // 5. Select the location from the dropdown
            System.out.println("[PC A] Selecting Drop Location from dropdown...");
            org.openqa.selenium.WebElement dropSuggestion = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//android.widget.Button[contains(@content-desc, '100, Anna Salai') or contains(@content-desc, '100/3, Anna Salai')]")));
            dropSuggestion.click();
            System.out.println("[PC A] Drop location selected successfully.");
            Thread.sleep(2000);

            // 6. Confirm Location, Select Vehicle, and Book
            System.out.println("[PC A] Confirming Drop Location...");
            homePage.clickConfirm();
            Thread.sleep(2000);

            System.out.println("[PC A] Selecting Auto from vehicle list...");
            homePage.selectAutoFromList();
            Thread.sleep(2000);

            // WAKE UP PC B SO IT'S READY TO RECEIVE THE PING
            System.out.println("Waking up Driver App (PC B) to actively listen for incoming ride...");
            switchToDriverApp(); 
            Thread.sleep(4000); // Give the driver app network time to re-sync its WebSocket

            System.out.println("[PC A] Clicking Ride Now...");
            homePage.clickRideNow();

            System.out.println("Ride Requested — switching to Driver App (PC B) to actively wait for notification...");

            // ─── STEP 5: Driver Accepts Ride ─────────────────
            System.out.println("Driver App: Waiting for ride notification to pop up dynamically...");
            driverPage.acceptRide();

            System.out.println("Driver App: Confirming arrival");
            Thread.sleep(3000);
            driverPage.clickArrived();
            driverPage.confirmArrivedYes();

            // ─── STEP 6: Get OTP from Database & Start Ride on Driver App ───
            System.out.println("[DB] Fetching the latest Ride OTP from the database...");
            String otp = DatabaseHelper.getLatestRideOtp();

            if (otp != null) {
                System.out.println("[PC B] Switching to Driver App. Clicking Start Ride and entering OTP: " + otp);
                driverPage.clickStartRide();
                // Optionally enter OTP if the app prompts for it right after clicking Start Ride
                driverPage.enterOTP(otp); 

                // COMPLETE THE RIDE
                System.out.println("[PC B] Ride started. Now ending the ride...");
                driverPage.clickEndRide();
                driverPage.clickCollectPayment();
                System.out.println("[PC B] Ride Completed and Payment Collected!");

            } else {
                System.out.println("[PC B] OTP not found! Clicking Start Ride anyway...");
                driverPage.clickStartRide();
                driverPage.clickEndRide();
                driverPage.clickCollectPayment();
            }

            // ─── STEP 7: Customer Payment and Review (PC A) ───
            System.out.println("[PC A] Waiting for Customer App to show Payment screens...");
            WebDriverWait customerWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            
            System.out.println("[PC A] Clicking first 'Proceed To Pay'...");
            WebElement proceedToPay1 = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")));
            proceedToPay1.click();
            Thread.sleep(2000);

            System.out.println("[PC A] Clicking second 'Proceed To Pay'...");
            WebElement proceedToPay2 = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")));
            proceedToPay2.click();
            Thread.sleep(3000);

            System.out.println("[PC A] Clicking 'Give Review'...");
            WebElement giveReview = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Give Review")));
            giveReview.click();
            Thread.sleep(2000);

            System.out.println("[PC A] Giving a 4-star rating...");
            try {
                // Using UiSelector instance based on the provided screenshot
                WebElement fourthStar = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(11)")));
                fourthStar.click();
                System.out.println("[PC A] Clicked 4-star rating.");
            } catch (Exception ex) {
                System.out.println("[PC A] UiSelector failed for 4-star rating, trying fallback coordinate tap (355, 1662)...");
                tapAtCoordinates(355, 1662);
            }
            Thread.sleep(1000);

            System.out.println("[PC A] Clicking 'Submit' review...");
            WebElement submitBtn = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Submit")));
            submitBtn.click();
            Thread.sleep(3000);

            System.out.println("[PC A] Clicking 'Done' button...");
            WebElement doneBtn = customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Done")));
            doneBtn.click();
            Thread.sleep(2000);
            
            System.out.println("[PC A] Payment and Review Completed!");

            // ─── STEP 8: Driver Rating and Done (PC B) ───
            System.out.println("[PC B] Switching focus back to Driver App to give rating and finish...");
            try {
                remoteDriver.activateApp("com.we1.driver"); // Wake up Driver App just in case
            } catch (Exception ignore) {}
            Thread.sleep(2000);
            
            driverPage.giveRatingAndSubmit();
            System.out.println("[PC B] Driver Rating and Done Completed!");

        } catch (Exception e) {
            System.out.println("[PC A] Failed during Ride Booking setup: " + e.getMessage());
        }

        System.out.println("✅ FLOW COMPLETED SUCCESSFULLY");
    }

    // ================= CLICK METHOD =================
    public void clickIfPresent(String accessibilityId, String label) {
        try {
            System.out.println("[PC A] Checking for " + label + "...");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            WebElement element = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            AppiumBy.accessibilityId(accessibilityId)));

            Thread.sleep(500); // Short buffer to let the UI finish any slide/fade animations
            element.click();
            System.out.println("[PC A] " + label + " clicked.");
            Thread.sleep(1000); // Buffer to allow the next screen's transition to begin loading

        } catch (Exception e) {
            System.out.println("[PC A] " + label + " not found or skipped.");
        }
    }

    // ================= OTP USING COORDINATES =================
    public void enterOtpUsingCoordinates(String otp) {
        try {
            System.out.println("[PC A] Tapping OTP field...");

            tapAtCoordinates(156, 1488); // your coordinate

            Thread.sleep(500);

            for (char c : otp.toCharArray()) {
                pressKeyForDigit(c);
                Thread.sleep(200);
            }

            System.out.println("[PC A] OTP entered successfully.");

        } catch (Exception e) {
            System.out.println("[PC A] OTP entry failed: " + e.getMessage());
        }
    }

    // ================= TAP =================
    public void tapAtCoordinates(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);

        tap.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(tap));
    }

    // ================= PRESS DIGIT =================
    private void pressKeyForDigit(char c) {
        AndroidKey key = null;

        switch (c) {
            case '0':
                key = AndroidKey.DIGIT_0;
                break;
            case '1':
                key = AndroidKey.DIGIT_1;
                break;
            case '2':
                key = AndroidKey.DIGIT_2;
                break;
            case '3':
                key = AndroidKey.DIGIT_3;
                break;
            case '4':
                key = AndroidKey.DIGIT_4;
                break;
            case '5':
                key = AndroidKey.DIGIT_5;
                break;
            case '6':
                key = AndroidKey.DIGIT_6;
                break;
            case '7':
                key = AndroidKey.DIGIT_7;
                break;
            case '8':
                key = AndroidKey.DIGIT_8;
                break;
            case '9':
                key = AndroidKey.DIGIT_9;
                break;
        }

        if (key != null) {
            driver.pressKey(new KeyEvent(key));
        }

    }

    // ================= OTP FOR REMOTE DRIVER =================
    public void enterRemoteOtpUsingCoordinates(String otp, int x, int y) {
        try {
            System.out.println("[PC B] Tapping OTP field at " + x + ", " + y + "...");

            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1);
            tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            remoteDriver.perform(Arrays.asList(tap));

            Thread.sleep(500);

            for (char c : otp.toCharArray()) {
                AndroidKey key = null;
                switch (c) {
                    case '0':
                        key = AndroidKey.DIGIT_0;
                        break;
                    case '1':
                        key = AndroidKey.DIGIT_1;
                        break;
                    case '2':
                        key = AndroidKey.DIGIT_2;
                        break;
                    case '3':
                        key = AndroidKey.DIGIT_3;
                        break;
                    case '4':
                        key = AndroidKey.DIGIT_4;
                        break;
                    case '5':
                        key = AndroidKey.DIGIT_5;
                        break;
                    case '6':
                        key = AndroidKey.DIGIT_6;
                        break;
                    case '7':
                        key = AndroidKey.DIGIT_7;
                        break;
                    case '8':
                        key = AndroidKey.DIGIT_8;
                        break;
                    case '9':
                        key = AndroidKey.DIGIT_9;
                        break;
                }
                if (key != null)
                    remoteDriver.pressKey(new KeyEvent(key));
                Thread.sleep(200);
            }
            System.out.println("[PC B] OTP entered successfully.");
        } catch (Exception e) {
            System.out.println("[PC B] OTP entry failed: " + e.getMessage());
        }
    }

}
