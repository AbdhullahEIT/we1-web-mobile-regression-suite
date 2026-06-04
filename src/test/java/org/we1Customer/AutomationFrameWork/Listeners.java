package org.we1Customer.AutomationFrameWork;

import java.io.IOException;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.we1Customer.resources.ExtentReporterNG;
import org.we1Customer.utils.AndroidActions;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import io.appium.java_client.android.AndroidDriver;

public class Listeners implements ITestListener {

    ExtentTest test;
    ExtentReports extent = ExtentReporterNG.getReporterObject();
    ThreadLocal<ExtentTest> extentTest = new ThreadLocal<ExtentTest>(); // Thread safe

    @Override
    public void onTestStart(ITestResult result) {
        test = extent.createTest(result.getMethod().getMethodName());
        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS, "Test Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        extentTest.get().fail(result.getThrowable());

        AndroidDriver driver = null;
        try {
            // driver is a protected field in BaseTest (superclass), so we need
            // getDeclaredField
            Class<?> clazz = result.getInstance().getClass();
            java.lang.reflect.Field driverField = null;
            while (clazz != null && driverField == null) {
                try {
                    driverField = clazz.getDeclaredField("driver");
                } catch (NoSuchFieldException e) {
                    clazz = clazz.getSuperclass();
                }
            }
            if (driverField != null) {
                driverField.setAccessible(true);
                driver = (AndroidDriver) driverField.get(result.getInstance());
            }
        } catch (Exception e1) {
            e1.printStackTrace();
        }

        try {
            String screenshotPath = getScreenshotPath(result.getMethod().getMethodName(), driver);
            extentTest.get().addScreenCaptureFromPath(screenshotPath, result.getMethod().getMethodName());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        // TODO Auto-generated method stub
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // TODO Auto-generated method stub
    }

    @Override
    public void onStart(ITestContext context) {
        // TODO Auto-generated method stub
    }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }

    public String getScreenshotPath(String testCaseName, AndroidDriver driver) throws IOException {
        java.io.File src = ((org.openqa.selenium.TakesScreenshot) driver)
                .getScreenshotAs(org.openqa.selenium.OutputType.FILE);
        String destinationFile = System.getProperty("user.dir") + "//reports//" + testCaseName + ".png";
        java.nio.file.Files.copy(src.toPath(), new java.io.File(destinationFile).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return destinationFile;
    }
}
