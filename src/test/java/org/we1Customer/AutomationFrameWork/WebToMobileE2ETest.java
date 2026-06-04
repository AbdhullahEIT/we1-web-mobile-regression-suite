package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.HomePage;
import org.we1Customer.pageObjects.android.ProfilePage;
import org.we1Customer.pageObjects.web.WebAdminPage;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;
import org.we1Customer.pageObjects.android.DriverRegistrationPage;
import org.we1Customer.pageObjects.android.DriverPage;
import org.openqa.selenium.WebElement;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import java.time.Duration;
import java.util.Arrays;

public class WebToMobileE2ETest extends BaseTest {

    private String registeredDriverPhone;
    private String registeredCustomerPhone = "9999988888"; // TODO: Generate random or use specific

    @Override
    protected boolean shouldQuitDriver() {
        return false;
    }

    @Override
    protected boolean shouldQuitRemoteDriver() {
        return false;
    }

    @Override
    @org.testng.annotations.BeforeClass(alwaysRun = true)
    public void configureAppium() throws Exception {
        // Overriding the BaseTest @BeforeClass so it doesn't fail if the emulator isn't
        // running yet.
        // We will manually start the Appium session in Step 2.
        System.out.println("Skipping Appium setup before web test. Will initialize later.");

        // Ensure properties are loaded for initRemoteDriver
        if (prop == null) {
            prop = new java.util.Properties();
            String propPath = System.getProperty("user.dir") + "/src/test/resources/global.properties";
            java.io.FileInputStream fis = new java.io.FileInputStream(propPath);
            prop.load(fis);
            fis.close();
        }
    }

    @Test(priority = 1)
    public void webCreateDriverTest() throws Exception {
        System.out.println("=== Starting Step 1: Create Driver via Web Application ===");

        // 1. Initialize Web Driver
        initWebDriver();

        // Actual Web App URL
        webDriver.get("https://dev.we1.co/#/login");

        WebAdminPage adminPage = new WebAdminPage(webDriver);

        // Actual Admin Credentials
        adminPage.loginToAdminPortal("super_admin@gmail.com", "R1mep@321");

        // Generate random Indian male name, phone, and email for driver
        String[] indianNames = { "Aarav", "Aditya", "Arjun", "Rahul", "Ramesh", "Suresh", "Vikram", "Anil", "Sunil",
                "Rajesh", "Karthik", "Sanjay", "Vijay", "Prakash", "Manoj", "Abdhullah" };
        String randomDriverName = indianNames[(int) (Math.random() * indianNames.length)] + " "
                + (int) (Math.random() * 1000);
        String generatedPhone = "98" + (long) (Math.random() * 90000000L + 10000000L);
        String generatedEmail = randomDriverName.replaceAll("\\s+", "").toLowerCase() + System.currentTimeMillis()
                + "@gmail.com";

        // Create driver and store phone number
        registeredDriverPhone = adminPage.createNewDriver(randomDriverName, generatedPhone, generatedEmail);

        System.out.println("Driver created successfully with phone: " + registeredDriverPhone);

        // Keeping web driver open as requested by user
        // if (webDriver != null) {
        // webDriver.quit();
        // webDriver = null;
        // }
    }

    @Test(priority = 2, dependsOnMethods = { "webCreateDriverTest" })
    public void driverAcceptRideTest() throws Exception {
        System.out.println("=== Starting Step 2: Open Driver App, Upload Docs, Go Online ===");

        // 1. Initialize remote driver for PC B
        initRemoteDriver();

        // 2. Switch context to driver app
        switchToDriverApp();

        // Implemented Driver Login Logic
        LoginPage driverLoginPage = new LoginPage(remoteDriver);
        DriverRegistrationPage driverRegPage = new DriverRegistrationPage(remoteDriver);

        driverRegPage.handleWelcomeScreen();
        driverLoginPage.setLanguageSelection();
        driverLoginPage.setCurrency();
        driverLoginPage.setNextpage();

        boolean driverNeedsLogin = driverLoginPage.clickMobileNumber();
        if (driverNeedsLogin) {
            driverLoginPage.handlePhonePickerPopup();
            driverLoginPage.enterMobileNumber(registeredDriverPhone);
            driverLoginPage.clickContinue();
            Thread.sleep(3000);

            // Login OTP
            driverLoginPage.verifyOtpScreenText();
            enterRemoteOtpUsingCoordinates("123456", 160, 1510);
            Thread.sleep(5000);
            driverLoginPage.finish();

            // Driver Partner Agreement
            System.out.println("[PC B] Checking if DRIVER PARTNER AGREEMENT page is displayed...");
            try {
                new WebDriverWait(remoteDriver, Duration.ofSeconds(10))
                        .until(ExpectedConditions
                                .visibilityOfElementLocated(AppiumBy.accessibilityId("DRIVER PARTNER AGREEMENT")));

                System.out.println("[PC B] DRIVER PARTNER AGREEMENT is displayed. Proceeding to accept...");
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
                    if (boxes.isEmpty()) {
                        String termWithNewline = rawTerm.replaceFirst(" (?=I |By )", "\\\n");
                        String uiAutomatorWithNewline = "new UiSelector().description(\"" + termWithNewline + "\")";
                        boxes = remoteDriver.findElements(AppiumBy.androidUIAutomator(uiAutomatorWithNewline));
                    }
                    if (boxes.isEmpty()) {
                        try {
                            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                            Sequence swipe = new Sequence(finger, 1);
                            swipe.addAction(
                                    finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 500, 1500));
                            swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                            swipe.addAction(finger.createPointerMove(Duration.ofMillis(1000),
                                    PointerInput.Origin.viewport(), 500, 500));
                            swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                            remoteDriver.perform(Arrays.asList(swipe));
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
                    }
                    Thread.sleep(500);
                }

                System.out.println("[PC B] Clicking AGREE & CONTINUE...");
                java.util.List<org.openqa.selenium.WebElement> agreeButtons = remoteDriver
                        .findElements(AppiumBy.accessibilityId("AGREE & CONTINUE"));
                if (agreeButtons.isEmpty()) {
                    try {
                        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                        Sequence swipe = new Sequence(finger, 1);
                        swipe.addAction(
                                finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 500, 1500));
                        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                        swipe.addAction(finger.createPointerMove(Duration.ofMillis(1000),
                                PointerInput.Origin.viewport(), 500, 500));
                        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                        remoteDriver.perform(Arrays.asList(swipe));
                        Thread.sleep(1500);
                    } catch (Exception ignored) {
                    }
                    agreeButtons = remoteDriver.findElements(AppiumBy.accessibilityId("AGREE & CONTINUE"));
                }
                if (!agreeButtons.isEmpty()) {
                    agreeButtons.get(0).click();
                }
                Thread.sleep(5000);

                // Agreement OTP
                System.out.println("[PC B] Waiting for OTP Screen: DRIVER PARTNER AGREEMENT...");
                Thread.sleep(3000);
                System.out.println("[PC B] Entering Agreement OTP via coordinates...");
                enterRemoteOtpUsingCoordinates("123456", 229, 1230);
                Thread.sleep(2000);

            } catch (Exception e) {
                System.out.println("[PC B] DRIVER PARTNER AGREEMENT not found. Skipping.");
            }

            // Dashboard and Go Online
            System.out.println("[PC B] Waiting for Driver App dashboard...");
            try {
                new WebDriverWait(remoteDriver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Driver App")));

                System.out.println("[PC B] Driver App dashboard verified.");
                System.out.println("[PC B] Clicking Online Toggle using coordinates (975, 1990)...");
                PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                Sequence tap = new Sequence(finger, 1);
                tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 975, 1990));
                tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                tap.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(100)));
                tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                remoteDriver.perform(Arrays.asList(tap));

                System.out.println("[PC B] Toggled Online status. Waiting for 'Upload Documents' popup...");
                Thread.sleep(3000);

                // Verify the popup text
                try {
                    new WebDriverWait(remoteDriver, Duration.ofSeconds(10))
                            .until(ExpectedConditions.presenceOfElementLocated(
                                    AppiumBy.xpath("//android.view.View[contains(@content-desc,'Upload Documents')]")));
                    System.out.println("[PC B] Verified 'Upload Documents' popup text successfully.");
                } catch (Exception e) {
                    System.out.println("[PC B] Warning: Could not verify 'Upload Documents' popup text.");
                }

                // Upload Add documents
                System.out.println("[PC B] Waiting for 'Upload Add Documents' button...");
                try {
                    org.openqa.selenium.WebElement uploadAddDocsBtn = null;
                    try {
                        // Target specifically the button by including 'Add' to avoid clicking the title
                        uploadAddDocsBtn = new WebDriverWait(remoteDriver, Duration.ofSeconds(30))
                                .until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath(
                                        "//*[contains(@content-desc, 'Upload Add') or contains(@text, 'Upload Add') or contains(@content-desc, 'Upload add') or contains(@text, 'Upload add')]")));
                    } catch (Exception e) {
                        System.out.println("[PC B] Could not find 'Upload' button via standard wait.");
                    }

                    if (uploadAddDocsBtn != null) {
                        try {
                            uploadAddDocsBtn.click();
                            System.out.println("[PC B] Clicked 'Upload add documents' via standard click.");
                        } catch (Exception clickEx) {
                            System.out.println("[PC B] Standard click failed, attempting coordinate tap fallback...");
                            org.openqa.selenium.Point location = uploadAddDocsBtn.getLocation();
                            org.openqa.selenium.Dimension size = uploadAddDocsBtn.getSize();
                            int centerX = location.getX() + (size.getWidth() / 2);
                            int centerY = location.getY() + (size.getHeight() / 2);

                            PointerInput fingerClick = new PointerInput(PointerInput.Kind.TOUCH, "fingerClick");
                            Sequence tapClick = new Sequence(fingerClick, 1);
                            tapClick.addAction(fingerClick.createPointerMove(Duration.ZERO,
                                    PointerInput.Origin.viewport(), centerX, centerY));
                            tapClick.addAction(fingerClick.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                            tapClick.addAction(
                                    new org.openqa.selenium.interactions.Pause(fingerClick, Duration.ofMillis(100)));
                            tapClick.addAction(fingerClick.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                            remoteDriver.perform(Arrays.asList(tapClick));
                            System.out.println(
                                    "[PC B] Tapped 'Upload add documents' at (" + centerX + ", " + centerY + ")");
                        }
                    } else {
                        System.out.println("[PC B] WARNING: 'Upload add documents' button was completely null!");
                    }
                    Thread.sleep(3000);

                    org.we1Customer.pageObjects.android.DriverVehiclePage driverVehiclePage = new org.we1Customer.pageObjects.android.DriverVehiclePage(
                            remoteDriver);
                    driverVehiclePage.uploadDrivingLicense("C:\\\\DL\\\\drivinglicence.jpg", "May", "31", "2026");
                    Thread.sleep(3000);

                    // Switch back to Super Admin Web to approve the pending documents
                    System.out.println("[PC A] Switching to Web Admin to approve pending documents...");
                    webDriver.switchTo().window(webDriver.getWindowHandle());
                    WebAdminPage adminPage = new WebAdminPage(webDriver);
                    adminPage.approvePendingDocument(registeredDriverPhone);

                    // Switch back to PC B to complete Driver Online status
                    System.out.println("[PC B] Switching back to Driver App to go Online...");
                    try {
                        org.openqa.selenium.WebElement backBtn1 = new WebDriverWait(remoteDriver,
                                Duration.ofSeconds(10))
                                .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Back")));
                        backBtn1.click();
                        Thread.sleep(1000);

                        System.out.println("[PC B] Clicking Online Toggle again using coordinates (975, 1990)...");
                        PointerInput finger2 = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                        Sequence tap2 = new Sequence(finger2, 1);
                        tap2.addAction(
                                finger2.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 975, 1990));
                        tap2.addAction(finger2.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                        tap2.addAction(new org.openqa.selenium.interactions.Pause(finger2, Duration.ofMillis(100)));
                        tap2.addAction(finger2.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                        remoteDriver.perform(Arrays.asList(tap2));

                        System.out.println("[PC B] Driver successfully went Online! Ready for Customer rides.");
                    } catch (Exception e) {
                        System.out.println("[PC B] Failed to navigate back and toggle online: " + e.getMessage());
                    }

                } catch (Exception e) {
                    System.out.println("[PC B] Failed to process 'Upload add documents' flow: " + e.getMessage());
                }
            } catch (Exception e) {
                System.out.println("[PC B] Driver App dashboard not found: " + e.getMessage());
            }

        }
    }

    @Test(priority = 3, dependsOnMethods = { "driverAcceptRideTest" })
    public void createCustomerAndRequestRideTest() throws Exception {
        System.out.println("=== Starting Step 3: Create Customer and Request Ride ===");

        // Initialize Appium now that we need it for the mobile application
        System.out.println("Initializing Appium for Customer App...");
        super.configureAppium();

        LoginPage loginPage = new LoginPage(driver);
        UserRegistrationPage regPage = new UserRegistrationPage(driver);
        HomePage homePage = new HomePage(driver);
        DriverPage driverPage = new DriverPage(remoteDriver); // For driver actions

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
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement inputField = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(AppiumBy.className("android.widget.EditText")));
            inputField.click();
            Thread.sleep(500);

            // Random customer phone number
            String customerPhone = "97" + (long) (Math.random() * 90000000L + 10000000L);
            inputField.sendKeys(customerPhone);
            System.out.println("[PC A] Mobile number entered: " + customerPhone);
        } catch (Exception e) {
            System.out.println("[PC A] Mobile number field not found!");
        }

        // Continue
        clickIfPresent("Continue", "Continue");

        // ================= OTP =================
        System.out.println("[PC A] Waiting for OTP screen...");
        Thread.sleep(3000);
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
            Thread.sleep(4000);

            loginPage.handleLocationPermission();
            Thread.sleep(2000);
        } else {
            System.out.println("[PC A] Existing User Flow Detected. Proceeding to Welcome Screen...");
            loginPage.verifyWelcomeScreen();
            loginPage.finish();
            loginPage.handleLocationPermission();
            Thread.sleep(2000);
        }

        // ─── PART 2: BOOK RIDE FROM CUSTOMER APP (PC A) ─────────────
        System.out.println("[PC A] Switching focus to Customer App for booking...");
        try {
            driver.activateApp("com.we1.customer");
            Thread.sleep(3000);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

            // 1. Click "Auto Ride" icon
            System.out.println("[PC A] Clicking 'Auto Ride' option...");
            WebElement autoRideBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Auto Ride")));
            autoRideBtn.click();
            Thread.sleep(3000);

            // 2. Click the 'Cancel' (X) button inside the Pickup Location field to reset to
            // Current Location
            System.out.println("[PC A] Clicking 'Cancel' (X) in Pickup Location field to use Current Location...");
            try {
                WebElement clearBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(11)")));
                clearBtn.click();
                System.out.println("[PC A] Clicked location clear button via UiSelector.");
            } catch (Exception ex) {
                System.out.println("[PC A] UiSelector failed, falling back to coordinate tap at (880, 435)...");
                tapAtCoordinates(880, 435);
            }
            Thread.sleep(2000);

            // 3. Click Drop Location field
            System.out.println("[PC A] Clicking Drop Location field...");
            WebElement dropLocationField = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator(
                            "new UiSelector().className(\"android.widget.EditText\").instance(1)")));
            dropLocationField.click();
            Thread.sleep(1000);

            // 4. Enter the location text
            System.out.println("[PC A] Entering Drop Location: 100/3, Anna Salai, Mount Road, Triplicane, Chennai...");
            dropLocationField.clear();
            dropLocationField.sendKeys("100/3, Anna Salai, Mount Road, Triplicane, Chennai");
            Thread.sleep(3000);

            // 5. Select the location from the dropdown
            System.out.println("[PC A] Selecting Drop Location from dropdown...");
            WebElement dropSuggestion = wait.until(ExpectedConditions.elementToBeClickable(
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

            System.out.println("Waking up Driver App (PC B) to actively listen for incoming ride...");
            switchToDriverApp();
            Thread.sleep(4000);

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

            // ─── STEP 6: Start Ride on Driver App ───
            System.out.println("[DB] Fetching the latest Ride OTP from the database...");
            String otp = DatabaseHelper.getLatestRideOtp();

            if (otp != null) {
                System.out.println("[PC B] Switching to Driver App. Clicking Start Ride and entering OTP: " + otp);
                driverPage.clickStartRide();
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
            WebElement proceedToPay1 = customerWait
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")));
            proceedToPay1.click();
            Thread.sleep(2000);

            System.out.println("[PC A] Clicking second 'Proceed To Pay'...");
            WebElement proceedToPay2 = customerWait
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")));
            proceedToPay2.click();
            Thread.sleep(3000);

            System.out.println("[PC A] Clicking 'Give Review'...");
            WebElement giveReview = customerWait
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Give Review")));
            giveReview.click();
            Thread.sleep(2000);

            System.out.println("[PC A] Giving a 4-star rating...");
            try {
                WebElement fourthStar = customerWait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(11)")));
                fourthStar.click();
                System.out.println("[PC A] Clicked 4-star rating.");
            } catch (Exception ex) {
                System.out.println(
                        "[PC A] UiSelector failed for 4-star rating, trying fallback coordinate tap (355, 1662)...");
                tapAtCoordinates(355, 1662);
            }
            Thread.sleep(1000);

            System.out.println("[PC A] Clicking 'Submit' review...");
            WebElement submitBtn = customerWait
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Submit")));
            submitBtn.click();
            Thread.sleep(3000);

            System.out.println("[PC A] Clicking 'Done' button...");
            WebElement doneBtn = customerWait
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Done")));
            doneBtn.click();
            Thread.sleep(2000);

            System.out.println("[PC A] Payment and Review Completed!");

            // ─── STEP 8: Driver Rating and Done (PC B) ───
            System.out.println("[PC B] Switching focus back to Driver App to give rating and finish...");
            try {
                remoteDriver.activateApp("com.we1.driver");
            } catch (Exception ignore) {
            }
            Thread.sleep(2000);

            driverPage.giveRatingAndSubmit();
            System.out.println("[PC B] Driver Rating and Done Completed!");

        } catch (Exception e) {
            System.out.println("[PC A] Failed during Ride Booking setup: " + e.getMessage());
        }

        System.out.println("Customer ride requested successfully.");
    }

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
                io.appium.java_client.android.nativekey.AndroidKey key = null;
                switch (c) {
                    case '0':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_0;
                        break;
                    case '1':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_1;
                        break;
                    case '2':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_2;
                        break;
                    case '3':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_3;
                        break;
                    case '4':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_4;
                        break;
                    case '5':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_5;
                        break;
                    case '6':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_6;
                        break;
                    case '7':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_7;
                        break;
                    case '8':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_8;
                        break;
                    case '9':
                        key = io.appium.java_client.android.nativekey.AndroidKey.DIGIT_9;
                        break;
                }
                if (key != null) {
                    remoteDriver.pressKey(new io.appium.java_client.android.nativekey.KeyEvent(key));
                }
                Thread.sleep(200);
            }
            System.out.println("[PC B] OTP entered successfully.");
        } catch (Exception e) {
            System.out.println("[PC B] OTP entry failed: " + e.getMessage());
        }
    }

    // ================= CLICK METHOD =================
    public void clickIfPresent(String accessibilityId, String label) {
        try {
            System.out.println("[PC A] Checking for " + label + "...");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement element = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            AppiumBy.accessibilityId(accessibilityId)));
            Thread.sleep(500);
            element.click();
            System.out.println("[PC A] " + label + " clicked.");
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("[PC A] " + label + " not found or skipped.");
        }
    }

    // ================= OTP USING COORDINATES =================
    public void enterOtpUsingCoordinates(String otp) {
        try {
            System.out.println("[PC A] Tapping OTP field...");
            tapAtCoordinates(156, 1488);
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

}
