package org.we1Customer.AutomationFrameWork;

import java.io.FileInputStream;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public class BaseTest {

    // WEB Driver → Web Application
    protected WebDriver webDriver;
    protected WebDriverWait webWait;

    // LOCAL driver → Customer App (this system)
    protected AndroidDriver driver;
    protected WebDriverWait wait;

    // ADD THIS
    protected String rideOTP;

    // REMOTE driver → Driver App (other system: 192.168.0.119)
    protected AndroidDriver remoteDriver;
    protected WebDriverWait remoteWait;

    protected Properties prop;

    /**
     * Override in subclass to use a different app (e.g. "driverAppLocation").
     * Default returns "appLocation" (Customer app).
     */
    protected String getAppLocationKey() {
        return "appLocation";
    }

    /**
     * Override in subclass to preserve app data between sessions.
     * Default is false (fresh app state).
     */
    protected boolean isNoReset() {
        return false;
    }

    /**
     * Override in subclass to keep the driver session alive after the test.
     */
    protected boolean shouldQuitDriver() {
        return true;
    }

    @BeforeClass(alwaysRun = true)
    public void configureAppium() throws Exception {

        prop = new Properties();
        String propPath = System.getProperty("user.dir") + "/src/test/resources/global.properties";
        FileInputStream fis = new FileInputStream(propPath);
        prop.load(fis);

        // ─── LOCAL: Customer App ──────────────────────────────────────────────
        UiAutomator2Options localOptions = new UiAutomator2Options();
        localOptions.setPlatformName(prop.getProperty("platformName"));
        localOptions.setAutomationName(prop.getProperty("automationName"));

        localOptions.setDeviceName(prop.getProperty("deviceName"));
        localOptions.setUdid(prop.getProperty("udid"));
        localOptions.setIgnoreHiddenApiPolicyError(true);
        localOptions.setCapability("adbExecTimeout", 200000);
        localOptions.setCapability("uiautomator2ServerLaunchTimeout", 200000);
        localOptions.setCapability("newCommandTimeout", 600);
        localOptions.setCapability("waitForIdleTimeout", 0);
        
        // This dramatically speeds up tests by bypassing Android animations completely!
        localOptions.setCapability("disableWindowAnimation", true);

        String systemPort = prop.getProperty("systemPort");
        if (systemPort != null) {
            localOptions.setSystemPort(Integer.parseInt(systemPort));
        }

        localOptions.setCapability("appium:waitForIdleTimeout", 0);
        localOptions.setCapability("androidDeviceReadyTimeout", 60);
        localOptions.setAdbExecTimeout(Duration.ofSeconds(120));
        localOptions.setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120));
        localOptions.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120));
        localOptions.setAutoGrantPermissions(true);
        localOptions.setNoReset(isNoReset());
        localOptions.setFullReset(false);
        localOptions.setAppPackage("com.we1.customer");
        localOptions.setAppWaitActivity("*");
        localOptions.setNewCommandTimeout(Duration.ofSeconds(2000));

        // Single session creation — all caps set above
        driver = new AndroidDriver(new URL(prop.getProperty("serverUrl")), localOptions);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        String appLocKey = getAppLocationKey();
        String appPkg = appLocKey.contains("driver") ? "com.we1.driver" : "com.we1.customer";

        installAppIfNotPresent(
                driver,
                appPkg,
                System.getProperty("user.dir") + prop.getProperty(appLocKey));
        driver.activateApp(appPkg);
        
        try {
            driver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "window_animation_scale", "0.5")));
            driver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "transition_animation_scale", "0.5")));
            driver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "animator_duration_scale", "0.5")));
            System.out.println("Set PC A Animation Scale to 0.5.");
        } catch (Exception e) {
            System.out.println("Could not set PC A animation scale: " + e.getMessage());
        }

        try {
            driver.setLocation(new org.openqa.selenium.html5.Location(13.0827, 80.2707, 10));
            System.out.println("Set LOCAL emulator location to Chennai.");
        } catch (Exception e) {
            System.out.println("Could not set local location: " + e.getMessage());
        }
    }

    public void installAppIfNotPresent(AndroidDriver targetDriver, String appPackage, String appPath) {
        try {
            if (!targetDriver.isAppInstalled(appPackage)) {
                System.out.println("Installing app: " + appPackage);
                targetDriver.installApp(appPath);
            } else {
                System.out.println("App already installed: " + appPackage);
            }
        } catch (Exception e) {
            System.out.println("Error installing app: " + e.getMessage());
        }
    }

    /**
     * Prevent Android 12+ battery optimizer from putting the Driver app to sleep
     * or cutting its GPS when the Customer app is in the foreground.
     */
    public void enableBackgroundLocation(AndroidDriver targetDriver) {

        System.out.println("Applying background keep-alive to driver app...");

        try {

            targetDriver.executeScript("mobile: shell", java.util.Map.of(
                    "command", "dumpsys",
                    "args", java.util.List.of("deviceidle", "whitelist", "+com.we1.driver")));

            targetDriver.executeScript("mobile: shell", java.util.Map.of(
                    "command", "cmd",
                    "args", java.util.List.of("appops", "set", "com.we1.driver", "RUN_IN_BACKGROUND", "allow")));

            targetDriver.executeScript("mobile: shell", java.util.Map.of(
                    "command", "am",
                    "args", java.util.List.of("set-standby-bucket", "com.we1.driver", "active")));

            targetDriver.executeScript("mobile: shell", java.util.Map.of(
                    "command", "pm",
                    "args",
                    java.util.List.of("grant", "com.we1.driver", "android.permission.ACCESS_BACKGROUND_LOCATION")));

        } catch (Exception e) {

            System.out.println("Failed to execute background keep-alive commands: " + e.getMessage());
        }
    }

    /**
     * Initializes the second Appium session for the Driver app.
     *
     * Supports:
     * - Two devices/emulators (recommended), OR
     * - Same machine with two Appium servers on different ports.
     *
     * Required in global.properties:
     * - remoteServerUrl
     * - remoteUdid
     * - remoteDeviceName (optional)
     * - remoteSystemPort (recommended, must differ from systemPort if same host)
     * - driverAppLocation
     */
    protected void initRemoteDriver() throws Exception {
        if (remoteDriver != null) {
            return;
        }

        if (prop == null) {
            prop = new Properties();
            String propPath = System.getProperty("user.dir") + "/src/test/resources/global.properties";
            FileInputStream fis = new FileInputStream(propPath);
            prop.load(fis);
            fis.close();
        }

        String remoteServerUrl = prop.getProperty("remoteServerUrl");
        System.out.println("REMOTE SERVER URL: " + remoteServerUrl);
        if (remoteServerUrl == null || remoteServerUrl.trim().isEmpty()) {
            // Fallback: allow using the same Appium server URL if user runs two servers
            remoteServerUrl = prop.getProperty("serverUrl");
        }

        UiAutomator2Options remoteOptions = new UiAutomator2Options();
        remoteOptions.setPlatformName(prop.getProperty("platformName"));
        remoteOptions.setAutomationName(prop.getProperty("automationName"));

        String remoteDeviceName = prop.getProperty("remoteDeviceName");
        if (remoteDeviceName != null && !remoteDeviceName.trim().isEmpty()) {
            remoteOptions.setDeviceName(remoteDeviceName);
        } else {
            remoteOptions.setDeviceName(prop.getProperty("deviceName"));
        }

        String remoteUdid = prop.getProperty("remoteUdid");
        if (remoteUdid != null && !remoteUdid.trim().isEmpty()) {
            remoteOptions.setUdid(remoteUdid);
        }

        remoteOptions.setIgnoreHiddenApiPolicyError(true);
        remoteOptions.setCapability("adbExecTimeout", 200000);
        remoteOptions.setCapability("uiautomator2ServerLaunchTimeout", 200000);
        remoteOptions.setCapability("newCommandTimeout", 600);
        remoteOptions.setCapability("waitForIdleTimeout", 0);
        
        // Dramatically speeds up remote test execution by killing animations natively
        remoteOptions.setCapability("disableWindowAnimation", true);

        String remoteSystemPort = prop.getProperty("remoteSystemPort");
        if (remoteSystemPort != null && !remoteSystemPort.trim().isEmpty()) {
            remoteOptions.setSystemPort(Integer.parseInt(remoteSystemPort));
        }

        remoteOptions.setCapability("appium:waitForIdleTimeout", 0);
        remoteOptions.setCapability("androidDeviceReadyTimeout", 60);
        remoteOptions.setAdbExecTimeout(Duration.ofSeconds(120));
        remoteOptions.setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120));
        remoteOptions.setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120));
        remoteOptions.setAutoGrantPermissions(true);
        remoteOptions.setNoReset(false); // Clears app data completely before the test
        remoteOptions.setFullReset(false);
        remoteOptions.setAppWaitActivity("*");
        remoteOptions.setNewCommandTimeout(Duration.ofSeconds(2000));

        String driverApkPath = prop.getProperty("driverAppLocation");
        if (driverApkPath != null && !driverApkPath.trim().isEmpty()) {
            String fullDriverApkPath = driverApkPath;
            // Only prepend user.dir if it's a relative path starting with /
            if (driverApkPath.startsWith("/")) {
                fullDriverApkPath = System.getProperty("user.dir") + driverApkPath;
            }
            System.out.println("Driver APK path for remote server: " + fullDriverApkPath);
            remoteOptions.setApp(fullDriverApkPath);
        } else {
            System.out.println("No Driver APK path provided. Using exact package and activity for INSTANT launch!");
            remoteOptions.setAppPackage("com.we1.driver");
            remoteOptions.setAppActivity("com.we1.driver.MainActivity");
        }

        // Single session creation — all caps set above. Appium Java Client will
        // automatically upload the APK to PC B!
        remoteDriver = new AndroidDriver(new URL(remoteServerUrl), remoteOptions);
        System.out.println("Remote driver session started successfully");
        remoteDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        remoteWait = new WebDriverWait(remoteDriver, Duration.ofSeconds(15));
        remoteDriver.activateApp("com.we1.driver");
        try {
            remoteDriver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "window_animation_scale", "0.5")));
            remoteDriver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "transition_animation_scale", "0.5")));
            remoteDriver.executeScript("mobile: shell", java.util.Map.of("command", "settings", "args",
                    java.util.List.of("put", "global", "animator_duration_scale", "0.5")));
            System.out.println("Set PC B Animation Scale to 0.5.");
        } catch (Exception e) {
            System.out.println("Could not set PC B animation scale: " + e.getMessage());
        }

        try {
            remoteDriver.setLocation(new org.openqa.selenium.html5.Location(13.0827, 80.2707, 10));
            System.out.println("Set REMOTE device location to Chennai.");
        } catch (Exception e) {
            System.out.println("Could not set remote location: " + e.getMessage());
        }
    }

    /**
     * Initializes the Web Driver for browser interactions.
     */
    protected void initWebDriver() {
        if (webDriver != null) {
            return;
        }
        System.out.println("Initializing Web Driver for Chrome...");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        // options.addArguments("--headless"); // Uncomment if you want to run headless

        webDriver = new ChromeDriver(options);

        webDriver.manage().window().maximize();
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        webWait = new WebDriverWait(webDriver, Duration.ofSeconds(15));
    }

    /**
     * Switch to the Driver App on the local emulator.
     * Installs it if it is not present.
     */
    public void switchToDriverApp() {
        System.out.println("Switching to Driver App...");

        if (remoteDriver == null) {
            throw new RuntimeException("Remote driver not initialized. Call initRemoteDriver() first.");
        }

        installAppIfNotPresent(
                remoteDriver,
                "com.we1.driver",
                System.getProperty("user.dir") + prop.getProperty("driverAppLocation"));

        try {
            remoteDriver.activateApp("com.we1.driver");
            remoteDriver.setSetting(io.appium.java_client.Setting.WAIT_FOR_IDLE_TIMEOUT, 0L);
            enableBackgroundLocation(remoteDriver);
        } catch (Exception e) {
            System.out.println("Error switching to Driver App: " + e.getMessage());
        }
    }

    /**
     * Switch to the Customer App on the local emulator.
     * Installs it if it is not present.
     */
    public void switchToCustomerApp() {
        System.out.println("Switching to Customer App...");
        String customerAppPackage = "com.we1.customer";
        String customerAppPath = System.getProperty("user.dir") + prop.getProperty("appLocation");

        try {
            if (!driver.isAppInstalled(customerAppPackage)) {
                System.out.println("Customer app not installed. Installing...");
                driver.installApp(customerAppPath);
            }
            driver.activateApp(customerAppPackage);
            driver.setSetting(io.appium.java_client.Setting.WAIT_FOR_IDLE_TIMEOUT, 0L);
        } catch (Exception e) {
            System.out.println("Error switching to Customer App: " + e.getMessage());
        }
    }

    protected boolean shouldQuitRemoteDriver() {
        return true;
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null && shouldQuitDriver()) {
            try {
                System.out.println("Closing Customer App forcefully...");
                driver.executeScript("mobile: shell",
                        java.util.Map.of("command", "am", "args", java.util.List.of("force-stop", "com.we1.customer")));
            } catch (Exception e) {
            }
            driver.quit();
            System.out.println("LOCAL driver session closed.");
        }
        if (remoteDriver != null && shouldQuitRemoteDriver()) {
            try {
                System.out.println("Closing Driver App forcefully on PC B...");
                remoteDriver.executeScript("mobile: shell",
                        java.util.Map.of("command", "am", "args", java.util.List.of("force-stop", "com.we1.driver")));
            } catch (Exception e) {
            }
            remoteDriver.quit();
            System.out.println("REMOTE driver session closed.");
        }
        // Keeping the web browser open for debugging
        // if (webDriver != null) {
        //     webDriver.quit();
        //     System.out.println("WEB driver session closed.");
        // }
    }
}
