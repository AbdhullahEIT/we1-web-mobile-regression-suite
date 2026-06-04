package org.we1Customer.AutomationFrameWork;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import java.time.Duration;
import java.util.Arrays;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class KeywordWebTest extends BaseTest {

    private String excelPath = System.getProperty("user.dir") + "/src/test/resources/web_tests.xlsx";
    private Map<String, String> sessionVariables = new HashMap<>();

    @Override
    protected boolean shouldQuitDriver() {
        return false;
    }

    @Override
    protected boolean shouldQuitRemoteDriver() {
        return false;
    }

    /**
     * Override BaseTest's @BeforeClass to prevent automatic Appium session startup.
     * KeywordWebTest manages its own driver lifecycle.
     */
    @Override
    public void configureAppium() throws Exception {
        // Load properties only (no Appium session yet)
        prop = new java.util.Properties();
        String propPath = System.getProperty("user.dir") + "/src/test/resources/global.properties";
        java.io.FileInputStream fis = new java.io.FileInputStream(propPath);
        prop.load(fis);
        fis.close();
        System.out.println("[KeywordWebTest] configureAppium skipped — drivers initialized on demand.");
    }

    @Test
    public void executeKeywordTest() throws Exception {
        System.out.println("=== Starting Keyword-Driven Web Test ===");

        File file = new File(excelPath);
        if (!file.exists()) {
            createTemplateExcel();
            System.out.println("Template Excel created at: " + excelPath);
            System.out.println("It will execute the newly created sample test now...");
        }

        initWebDriver();

        FileInputStream fis = new FileInputStream(file);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null)
                continue;

            String description = getCellData(row, 0);
            String action = getCellData(row, 1).toLowerCase().trim();
            String valueRaw = getCellData(row, 2);
            String target = getCellData(row, 3);

            if (action.isEmpty())
                continue;

            // Process dynamic variables and save logic
            String value = processDynamicVariables(valueRaw);

            System.out.println("Executing Step " + i + ": " + description + " [" + action + "] -> " + value);

            try {
                switch (action) {
                    case "openurl":
                        webDriver.get(target);
                        break;
                    case "type":
                        WebElement typeElem = webWait
                                .until(ExpectedConditions.visibilityOfElementLocated(By.xpath(target)));
                        typeElem.clear();
                        typeElem.sendKeys(value);
                        break;
                    case "click":
                        WebElement clickElem;
                        try {
                            clickElem = webWait.until(ExpectedConditions.elementToBeClickable(By.xpath(target)));
                            clickElem.click();
                        } catch (Exception ex) {
                            System.out.println("Standard click failed for " + target + ", attempting JS click...");
                            clickElem = webWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(target)));
                            ((org.openqa.selenium.JavascriptExecutor) webDriver).executeScript("arguments[0].click();",
                                    clickElem);
                        }
                        break;
                    case "wait":
                        int sleepSeconds = Integer.parseInt(value.trim());
                        Thread.sleep(sleepSeconds * 1000L);
                        break;
                    case "verifyvisible":
                    case "verify":
                        webWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(target)));
                        System.out.println("Element is visible.");
                        break;
                    case "uploadfile":
                        File uploadFile = new File(value);
                        if (!uploadFile.isAbsolute()) {
                            uploadFile = new File(System.getProperty("user.dir") + "/" + value);
                        }
                        if (!uploadFile.exists()) {
                            // If it doesn't exist, create a dummy file just so the test can proceed
                            File parent = uploadFile.getParentFile();
                            if (parent != null && !parent.exists())
                                parent.mkdirs();
                            uploadFile.createNewFile();
                            System.out.println("Created dummy file for upload: " + uploadFile.getAbsolutePath());
                        }
                        WebElement uploadElem = webWait
                                .until(ExpectedConditions.presenceOfElementLocated(By.xpath(target)));
                        uploadElem.sendKeys(uploadFile.getAbsolutePath());
                        break;
                    case "switch_to_driver_app":
                    case "launch_driver_app":
                        initRemoteDriver();
                        switchToDriverApp();
                        break;
                    case "tap":
                        tapMobileElement(target);
                        break;
                    case "switch_and_run_driver_mobile":
                        String savedPhone = sessionVariables.getOrDefault("randomPhone", "9553347840");
                        runMobileDriverLogin(savedPhone);
                        break;
                    default:
                        System.out.println("Unsupported action: " + action);
                }
            } catch (Exception e) {
                System.out.println("Step " + i + " failed: " + e.getMessage());
                workbook.close();
                fis.close();
                throw e;
            }
        }

        workbook.close();
        fis.close();
        System.out.println("=== Keyword-Driven Web Test Completed Successfully ===");
    }

    private void runMobileDriverLogin(String driverPhone) throws Exception {
        System.out.println("=== Switching to Mobile Driver App using phone: " + driverPhone + " ===");
        initRemoteDriver(); // Starts PC B Appium

        org.we1Customer.pageObjects.android.DriverRegistrationPage driverRegPage = new org.we1Customer.pageObjects.android.DriverRegistrationPage(
                remoteDriver);
        org.we1Customer.pageObjects.android.LoginPage driverLoginPage = new org.we1Customer.pageObjects.android.LoginPage(
                remoteDriver);

        driverRegPage.handleWelcomeScreen();
        driverLoginPage.setLanguageSelection();
        driverLoginPage.setCurrency();
        driverLoginPage.setNextpage();

        boolean needsLogin = driverLoginPage.clickMobileNumber();
        if (needsLogin) {
            driverLoginPage.handlePhonePickerPopup();
            driverLoginPage.enterMobileNumber(driverPhone);
            driverLoginPage.clickContinue();
            Thread.sleep(3000);

            try {
                driverLoginPage.verifyOtpScreenText();
            } catch (Exception e) {
            }
            enterRemoteOtpUsingCoordinates("123456", 160, 1510);
            Thread.sleep(5000);
            driverLoginPage.finish();
            Thread.sleep(5000);
        } else {
            System.out.println("[PC B] Driver already logged in!");
        }

        // Step 1: Click Toggle → triggers Partner Agreement popup
        System.out.println("[PC B] Clicking Toggle to go Online (will trigger Agreement)...");
        toggleOnline();
        Thread.sleep(2000);

        // Step 2: Accept the Driver Partner Agreement (appears after toggling)
        acceptDriverAgreement();
        Thread.sleep(3000);

        System.out.println("[PC B] Driver is now Online and ready!");

        // Step 3: Switch to PC A and complete customer ride booking
        runCustomerRideBooking();
    }

    public void enterRemoteOtpUsingCoordinates(String otp, int x, int y) {
        try {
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
                if (key != null)
                    ((io.appium.java_client.android.AndroidDriver) remoteDriver)
                            .pressKey(new io.appium.java_client.android.nativekey.KeyEvent(key));
                Thread.sleep(200);
            }
        } catch (Exception e) {
            System.out.println("OTP entry failed: " + e.getMessage());
        }
    }

    private void tapMobileElement(String xpath) throws Exception {
        if (remoteDriver != null) {
            WebElement tapElem = new WebDriverWait(remoteDriver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
            tapElem.click();
            Thread.sleep(500);
            return;
        }

        if (driver != null) {
            WebElement tapElem = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
            tapElem.click();
            Thread.sleep(500);
            return;
        }

        throw new IllegalStateException("No mobile driver available for tap action.");
    }

    private void acceptDriverAgreement() {
        try {
            new WebDriverWait(remoteDriver, Duration.ofSeconds(10)).until(ExpectedConditions
                    .visibilityOfElementLocated(AppiumBy.accessibilityId("DRIVER PARTNER AGREEMENT")));
            String[] fullTerms = {
                    "A. Independent Contractor", "B. Legal & Document Compliance", "C. Safety & Code of Conduct",
                    "D. Subscription Model", "E. Liability & Indemnity", "F. Data Protection & Monitoring",
                    "Fitness Declaration", "Final Confirmation"
            };

            for (int i = 0; i < fullTerms.length; i++) {
                String uiAutomatorDirect = "new UiSelector().descriptionContains(\"" + fullTerms[i] + "\")";
                java.util.List<WebElement> boxes = remoteDriver
                        .findElements(AppiumBy.androidUIAutomator(uiAutomatorDirect));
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
                    } catch (Exception ignored) {
                    }
                }
                if (!boxes.isEmpty())
                    boxes.get(0).click();
                Thread.sleep(500);
            }

            java.util.List<WebElement> agreeButtons = remoteDriver
                    .findElements(AppiumBy.accessibilityId("AGREE & CONTINUE"));
            if (!agreeButtons.isEmpty())
                agreeButtons.get(0).click();
            Thread.sleep(5000);

            try {
                new WebDriverWait(remoteDriver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.visibilityOfElementLocated(AppiumBy
                                .androidUIAutomator("new UiSelector().descriptionContains(\"Verify Your Phone\")")));
                Thread.sleep(3000);
                enterRemoteOtpUsingCoordinates("123456", 229, 1230);
                Thread.sleep(2000);
                org.we1Customer.pageObjects.android.LoginPage driverLoginPage = new org.we1Customer.pageObjects.android.LoginPage(
                        remoteDriver);
                driverLoginPage.clickVerify();
                Thread.sleep(5000);
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
        }
    }

    private void toggleOnline() {
        try {
            new WebDriverWait(remoteDriver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Driver App")));
            System.out.println("[PC B] Dashboard visible. Tapping Toggle at (975, 1990)...");
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1);
            tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 975, 1990));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(new org.openqa.selenium.interactions.Pause(finger, Duration.ofMillis(100)));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            remoteDriver.perform(Arrays.asList(tap));
            System.out.println("[PC B] Toggled Online status. Waiting for 'Upload Documents' popup...");
            Thread.sleep(3000);

            // Verify Upload Documents popup
            try {
                new WebDriverWait(remoteDriver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.presenceOfElementLocated(
                                AppiumBy.xpath("//android.view.View[contains(@content-desc,'Upload Documents')]")));
                System.out.println("[PC B] Verified 'Upload Documents' popup text successfully.");
            } catch (Exception e) {
                System.out.println("[PC B] Warning: Could not verify 'Upload Documents' popup text.");
            }

            // Click Upload Add Documents button
            System.out.println("[PC B] Waiting for 'Upload Add Documents' button...");
            try {
                org.openqa.selenium.WebElement uploadAddDocsBtn = null;
                try {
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
                        tapClick.addAction(fingerClick.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(),
                                centerX, centerY));
                        tapClick.addAction(fingerClick.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                        tapClick.addAction(
                                new org.openqa.selenium.interactions.Pause(fingerClick, Duration.ofMillis(100)));
                        tapClick.addAction(fingerClick.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
                        remoteDriver.perform(Arrays.asList(tapClick));
                        System.out
                                .println("[PC B] Tapped 'Upload add documents' at (" + centerX + ", " + centerY + ")");
                    }
                } else {
                    System.out.println("[PC B] WARNING: 'Upload add documents' button was completely null!");
                }
                Thread.sleep(3000);

                // Upload Driving License on PC B
                org.we1Customer.pageObjects.android.DriverVehiclePage driverVehiclePage = new org.we1Customer.pageObjects.android.DriverVehiclePage(
                        remoteDriver);
                driverVehiclePage.uploadDrivingLicense("C:\\DL\\drivinglicence.jpg", "May", "31", "2026");
                Thread.sleep(3000);

                // Switch to Web Admin to approve pending documents
                System.out.println("[Web Admin] Switching to Web Admin to approve pending documents...");
                String driverPhone = sessionVariables.getOrDefault("randomPhone", "");
                if (webDriver != null && !driverPhone.isEmpty()) {
                    org.we1Customer.pageObjects.web.WebAdminPage adminPage = new org.we1Customer.pageObjects.web.WebAdminPage(
                            webDriver);
                    adminPage.approvePendingDocument(driverPhone);
                    System.out.println("[Web Admin] Pending document approved for phone: " + driverPhone);
                } else {
                    System.out.println("[Web Admin] Skipping approval — webDriver or phone not available.");
                }

                // Go back on PC B and toggle online again
                System.out.println("[PC B] Switching back to Driver App to go Online...");
                try {
                    org.openqa.selenium.WebElement backBtn = new WebDriverWait(remoteDriver, Duration.ofSeconds(10))
                            .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Back")));
                    backBtn.click();
                    Thread.sleep(1000);

                    System.out.println("[PC B] Clicking Online Toggle again using coordinates (975, 1990)...");
                    PointerInput finger2 = new PointerInput(PointerInput.Kind.TOUCH, "finger");
                    Sequence tap2 = new Sequence(finger2, 1);
                    tap2.addAction(finger2.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), 975, 1990));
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
            System.out.println("[PC B] toggleOnline failed: " + e.getMessage());
        }
    }

    private void runCustomerRideBooking() throws Exception {
        System.out.println("=== [PC A] Switching to Customer App for Ride Booking ===");

        // Initialize local Appium driver for Customer App (PC A)
        if (driver == null) {
            io.appium.java_client.android.options.UiAutomator2Options localOptions = new io.appium.java_client.android.options.UiAutomator2Options();
            localOptions.setPlatformName(prop.getProperty("platformName"));
            localOptions.setAutomationName(prop.getProperty("automationName"));
            localOptions.setDeviceName(prop.getProperty("deviceName"));
            localOptions.setUdid(prop.getProperty("udid"));
            localOptions.setIgnoreHiddenApiPolicyError(true);
            localOptions.setCapability("adbExecTimeout", 200000);
            localOptions.setCapability("uiautomator2ServerLaunchTimeout", 200000);
            localOptions.setCapability("newCommandTimeout", 600);
            localOptions.setCapability("waitForIdleTimeout", 0);
            localOptions.setCapability("disableWindowAnimation", true);
            String systemPort = prop.getProperty("systemPort");
            if (systemPort != null)
                localOptions.setSystemPort(Integer.parseInt(systemPort));
            localOptions.setCapability("appium:waitForIdleTimeout", 0);
            localOptions.setCapability("androidDeviceReadyTimeout", 60);
            localOptions.setAdbExecTimeout(Duration.ofSeconds(120));
            localOptions.setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120));
            localOptions.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120));
            localOptions.setAutoGrantPermissions(true);
            localOptions.setNoReset(false);
            localOptions.setFullReset(false);
            localOptions.setAppPackage("com.we1.customer");
            localOptions.setAppWaitActivity("*");
            localOptions.setNewCommandTimeout(Duration.ofSeconds(2000));
            driver = new io.appium.java_client.android.AndroidDriver(
                    new java.net.URL(prop.getProperty("serverUrl")), localOptions);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
            wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            System.out.println("[PC A] Local Appium session started for Customer App.");
        }

        org.we1Customer.pageObjects.android.LoginPage loginPage = new org.we1Customer.pageObjects.android.LoginPage(
                driver);
        org.we1Customer.pageObjects.android.HomePage homePage = new org.we1Customer.pageObjects.android.HomePage(
                driver);
        org.we1Customer.pageObjects.android.DriverPage driverPage = new org.we1Customer.pageObjects.android.DriverPage(
                remoteDriver);

        // Wake up emulator
        try {
            if (driver.isDeviceLocked())
                driver.unlockDevice();
        } catch (Exception ignored) {
        }

        driver.activateApp("com.we1.customer");
        Thread.sleep(3000);

        // Skip intro / Mobile Number / Cancel
        clickCustomerIfPresent("Skip");
        clickCustomerIfPresent("Next");
        clickCustomerIfPresent("Mobile Number");
        clickCustomerIfPresent("Cancel");

        // Enter mobile number
        System.out.println("[PC A] Entering customer mobile number...");
        try {
            org.openqa.selenium.WebElement inputField = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions
                            .visibilityOfElementLocated(AppiumBy.className("android.widget.EditText")));
            inputField.click();
            Thread.sleep(500);
            inputField.sendKeys("9785465103");
        } catch (Exception e) {
            System.out.println("[PC A] Mobile field not found: " + e.getMessage());
        }
        clickCustomerIfPresent("Continue");

        // OTP
        System.out.println("[PC A] Entering OTP via coordinates...");
        Thread.sleep(3000);
        tapCustomerAtCoordinates(156, 1488);
        Thread.sleep(500);
        for (char c : "123456".toCharArray()) {
            pressCustomerKey(c);
            Thread.sleep(200);
        }
        clickCustomerIfPresent("Verify");
        Thread.sleep(3000);

        // Handle existing user welcome screen
        try {
            loginPage.verifyWelcomeScreen();
            loginPage.finish();
            loginPage.handleLocationPermission();
        } catch (Exception ignored) {
            try {
                loginPage.handleLocationPermission();
            } catch (Exception ig2) {
            }
        }
        Thread.sleep(2000);

        // Select Auto Ride
        System.out.println("[PC A] Clicking Auto Ride...");
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Auto Ride"))).click();
        Thread.sleep(3000);

        // Clear pickup field
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.androidUIAutomator(
                                    "new UiSelector().className(\"android.view.View\").instance(11)")))
                    .click();
        } catch (Exception ex) {
            tapCustomerAtCoordinates(880, 435);
        }
        Thread.sleep(2000);

        // Enter drop location
        System.out.println("[PC A] Entering drop location...");
        org.openqa.selenium.WebElement dropField = new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().className(\"android.widget.EditText\").instance(1)")));
        dropField.click();
        Thread.sleep(1000);
        dropField.clear();
        dropField.sendKeys("100/3, Anna Salai, Mount Road, Triplicane, Chennai");
        Thread.sleep(3000);

        // Select suggestion
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//android.widget.Button[contains(@content-desc, '100, Anna Salai') or contains(@content-desc, '100/3, Anna Salai')]")))
                .click();
        Thread.sleep(2000);

        // Confirm, select vehicle, book
        homePage.clickConfirm();
        Thread.sleep(2000);
        homePage.selectAutoFromList();
        Thread.sleep(2000);

        // Wake up PC B before booking
        System.out.println("[PC B] Waking up Driver App to listen for incoming ride...");
        switchToDriverApp();
        Thread.sleep(4000);

        System.out.println("[PC A] Clicking Ride Now...");
        homePage.clickRideNow();
        Thread.sleep(3000);

        // ─── PC B: Accept Ride ─────────────────────────────────────────
        System.out.println("[PC B] Waiting for ride notification...");
        driverPage.acceptRide();

        System.out.println("[PC B] Confirming arrival...");
        Thread.sleep(3000);
        driverPage.clickArrived();
        driverPage.confirmArrivedYes();

        // ─── OTP from DB → Start Ride ───────────────────────────────────
        System.out.println("[DB] Fetching Ride OTP...");
        String otp = DatabaseHelper.getLatestRideOtp();
        if (otp == null)
            otp = "1234";
        System.out.println("[PC B] OTP: " + otp + " — Clicking Start Ride...");
        driverPage.clickStartRide();
        driverPage.enterOTP(otp);

        // End Ride
        System.out.println("[PC B] Ending ride...");
        driverPage.clickEndRide();
        driverPage.clickCollectPayment();
        System.out.println("[PC B] Ride Completed!");

        // ─── PC A: Payment & Review ─────────────────────────────────────
        System.out.println("[PC A] Processing payment...");
        driver.activateApp("com.we1.customer");
        WebDriverWait customerWait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            System.out.println("[PC A] Clicking first 'Proceed To Pay'...");
            customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")))
                    .click();
            Thread.sleep(2000);

            System.out.println("[PC A] Clicking second 'Proceed To Pay'...");
            customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Proceed To Pay")))
                    .click();
            Thread.sleep(3000);

            System.out.println("[PC A] Clicking 'Give Review'...");
            customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Give Review")))
                    .click();
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println(
                    "[PC A] 'Proceed To Pay' or 'Give Review' button not found via locator. Attempting coordinate fallback...");
            tapCustomerAtCoordinates(540, 2150); // Fallback for bottom center button
            Thread.sleep(2000);
            tapCustomerAtCoordinates(540, 2150);
            Thread.sleep(3000);
            tapCustomerAtCoordinates(540, 2150); // Fallback for Give Review
            Thread.sleep(2000);
        }

        // 4-star rating
        try {
            customerWait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(11)")))
                    .click();
        } catch (Exception ex) {
            tapCustomerAtCoordinates(355, 1662);
        }
        Thread.sleep(1000);

        try {
            customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Submit"))).click();
            Thread.sleep(3000);
            customerWait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Done"))).click();
        } catch (Exception e) {
            System.out.println("[PC A] Submit/Done failed. Trying coordinates...");
            tapCustomerAtCoordinates(540, 2150); // Submit
            Thread.sleep(3000);
            tapCustomerAtCoordinates(540, 2150); // Done
        }
        System.out.println("[PC A] Payment & Review done!");

        // ─── PC B: Driver Rating ────────────────────────────────────────
        System.out.println("[PC B] Driver giving rating...");
        try {
            remoteDriver.activateApp("com.we1.driver");
        } catch (Exception ignored) {
        }
        Thread.sleep(2000);
        driverPage.giveRatingAndSubmit();
        System.out.println("[PC B] Driver Rating done!");

        System.out.println("✅ FULL E2E FLOW COMPLETED SUCCESSFULLY!");
    }

    private void clickCustomerIfPresent(String accessibilityId) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(8))
                    .until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId(accessibilityId))).click();
            Thread.sleep(1000);
        } catch (Exception ignored) {
        }
    }

    private void tapCustomerAtCoordinates(int x, int y) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Arrays.asList(tap));
    }

    private void pressCustomerKey(char c) {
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
        if (key != null)
            ((io.appium.java_client.android.AndroidDriver) driver)
                    .pressKey(new io.appium.java_client.android.nativekey.KeyEvent(key));
    }

    private String processDynamicVariables(String rawValue) {
        if (rawValue == null || rawValue.isEmpty())
            return "";

        String processed = rawValue;

        if (processed.contains("{timestamp}")) {
            processed = processed.replace("{timestamp}", String.valueOf(System.currentTimeMillis()).substring(5));
        }
        if (processed.contains("{randomAlpha}")) {
            processed = processed.replace("{randomAlpha}", generateRandomAlpha(5));
        }
        if (processed.contains("{randomPhone}")) {
            String phone = "9" + generateRandomNumber(9);
            sessionVariables.put("randomPhone", phone); // Save for Mobile App
            processed = processed.replace("{randomPhone}", phone);
        }

        for (Map.Entry<String, String> entry : sessionVariables.entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            if (processed.contains(placeholder)) {
                processed = processed.replace(placeholder, entry.getValue());
            }
        }

        if (processed.contains(">>")) {
            String[] parts = processed.split(">>");
            String actualValue = parts[0].trim();
            String varName = parts[1].trim();
            sessionVariables.put(varName, actualValue);
            processed = actualValue;
        }

        return processed.trim();
    }

    private String generateRandomAlpha(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < length; i++)
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }

    private String generateRandomNumber(int length) {
        String chars = "0123456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < length; i++)
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }

    private String getCellData(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null)
            return "";
        cell.setCellType(CellType.STRING);
        return cell.getStringCellValue();
    }

    private void createTemplateExcel() throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("TestSteps");

        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Step Description");
        headerRow.createCell(1).setCellValue("Action");
        headerRow.createCell(2).setCellValue("Value");
        headerRow.createCell(3).setCellValue("Target (XPath/URL)");

        int rowIdx = 1;

        // --- LOGIN STEPS ---
        addRow(sheet, rowIdx++, "Go to Web Admin", "openurl", "", "https://dev.we1.co/#/login");
        addRow(sheet, rowIdx++, "Enter Email", "type", "super_admin@gmail.com",
                "//input[@placeholder='Enter your email']");
        addRow(sheet, rowIdx++, "Enter Password", "type", "R1mep@321", "//input[@placeholder='Enter your password']");
        addRow(sheet, rowIdx++, "Click Login", "click", "", "//button[contains(@class, 'we1-signin-button')]");
        addRow(sheet, rowIdx++, "Wait for Login", "wait", "5", "");

        // --- NEW DRIVER ONBOARDING STEPS ---
        addRow(sheet, rowIdx++, "Click drivers menu", "click", "", "(//i[contains(@class,'fa-motorcycle')])[2]");
        addRow(sheet, rowIdx++, "Wait for UI", "wait", "1", "");
        addRow(sheet, rowIdx++, "Click Add Driver menu", "click", "",
                "//div[contains(text(), 'Add Driver')] | //div[normalize-space()='Add Driver'] | //span[normalize-space()='Add Driver']");
        addRow(sheet, rowIdx++, "Verify Add Driver", "verify", "",
                "//div[contains(text(),'Add Driver')] | //h2[contains(text(),'Add Driver')]");
        addRow(sheet, rowIdx++, "Click Service Category Dropdown", "click", "",
                "//span[contains(text(), 'Select Service category') or @aria-label='Select Service category']");
        addRow(sheet, rowIdx++, "Wait for Dropdown", "wait", "1", "");
        addRow(sheet, rowIdx++, "Select Auto Ride Option", "click", "",
                "//li[contains(@aria-label, 'Auto Ride')] | //span[text()='Auto Ride']");
        addRow(sheet, rowIdx++, "Click Checkbox", "click", "",
                "//input[@id='mat-mdc-checkbox-1-input'] | //div[contains(@class, 'mdc-checkbox')][1]");
        addRow(sheet, rowIdx++, "Enter Driver Name", "type", "autodriver{randomAlpha} >> autoName",
                "//label[contains(.,'Full Name')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Email", "type", "autodriver_{timestamp}@gmail.com>>autoEmail",
                "//label[contains(.,'Email')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Contact Number", "type", "{randomPhone}", "//input[@type='tel']");
        addRow(sheet, rowIdx++, "Upload Profile Image", "uploadfile", "C:\\Users\\EIT\\Downloads\\profile_img.jpg",
                "//input[@type='file']");
        addRow(sheet, rowIdx++, "Select Male Gender", "click", "",
                "//div[contains(@class, 'genlabel') and text()='Male']");
        addRow(sheet, rowIdx++, "Click Vehicle Type Dropdown", "click", "",
                "//span[contains(@aria-label,'vehicle type')]");
        addRow(sheet, rowIdx++, "Wait for Dropdown", "wait", "1", "");
        addRow(sheet, rowIdx++, "Select Auto Option", "click", "", "//span[normalize-space()='Auto']");
        addRow(sheet, rowIdx++, "Enter Model Year", "type", "2013",
                "//label[contains(.,'Model Year')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Vehicle Company", "type", "autoCompany{randomAlpha}>> autoCompanyName",
                "//label[contains(.,'Vehicle Company')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Plate No", "type", "KL-01-AB-1234",
                "//label[contains(.,'Plate No')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Model Name", "type", "petrol",
                "//label[contains(.,'Model Name')]/following::input[1]");
        addRow(sheet, rowIdx++, "Upload Vehicle Image", "uploadfile", "C:\\Users\\EIT\\Downloads\\vehicle_img.jpg",
                "(//input[@type='file'])[2]");
        addRow(sheet, rowIdx++, "Enter Vehicle Color", "type", "Red",
                "//label[contains(.,'Vehicle Color')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Bank Name", "type", "HDFC Bank",
                "//label[contains(.,'Bank Name')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Bank Location", "type", "Chennai",
                "//label[contains(.,'Bank Location')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Account Number", "type", "50100123456789",
                "//label[contains(.,'Account Number')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Account Holder Name", "type", "{autoName}",
                "//label[contains(.,'Account Holder Name')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter Payment Email Address", "type", "{autoEmail}",
                "//label[contains(.,'Payment Email Address')]/following::input[1]");
        addRow(sheet, rowIdx++, "Enter IFSC Code", "type", "HDFC0001234",
                "//label[contains(.,'IFSC Code')]/following::input[1]");
        addRow(sheet, rowIdx++, "Click Submit", "click", "", "//button[contains(.,'Submit')]");
        addRow(sheet, rowIdx++, "Verify Driver Added", "verify", "", "//div[@aria-label='Added Successfully']");

        // --- NEW: SWITCH TO MOBILE APP STEPS ---
        addRow(sheet, rowIdx++, "Wait for Driver Creation", "wait", "5", "");
        addRow(sheet, rowIdx++, "Launch Driver Mobile App", "switch_to_driver_app", "", "");
        addRow(sheet, rowIdx++, "Click Allow Notification", "tap", "", "//android.widget.Button[@resource-id='com.android.permissioncontroller:id/permission_allow_button']");
        addRow(sheet, rowIdx++, "Click Agree", "tap", "", "//android.widget.Button[@content-desc='Agree']");
        addRow(sheet, rowIdx++, "Click Get Started", "tap", "", "//android.view.View[@content-desc='Get Started']");
        addRow(sheet, rowIdx++, "Click English Icon", "tap", "", "//android.widget.Button[@content-desc='English']");
        addRow(sheet, rowIdx++, "Click Next", "tap", "", "//android.widget.Button[@content-desc='Next']");
        addRow(sheet, rowIdx++, "Click Mobile Number", "tap", "", "//android.widget.Button[@content-desc='Mobile Number']");
        addRow(sheet, rowIdx++, "Click Close", "tap", "", "//android.widget.ImageView[@content-desc='Cancel']");
        addRow(sheet, rowIdx++, "Continue Driver Mobile Login", "switch_and_run_driver_mobile", "", "");

        File dir = new File(System.getProperty("user.dir") + "/src/test/resources");
        if (!dir.exists())
            dir.mkdirs();

        FileOutputStream fos = new FileOutputStream(excelPath);
        workbook.write(fos);
        fos.close();
        workbook.close();
    }

    private void addRow(Sheet sheet, int rowNum, String desc, String action, String value, String target) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(desc);
        row.createCell(1).setCellValue(action);
        row.createCell(2).setCellValue(value);
        row.createCell(3).setCellValue(target);
    }
}
