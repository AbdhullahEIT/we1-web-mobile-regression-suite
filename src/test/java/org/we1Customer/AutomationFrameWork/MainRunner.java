package org.we1Customer.AutomationFrameWork;

import org.testng.TestNG;

public class MainRunner {
    public static void main(String[] args) {
        System.out.println("Starting TestNG Programmatically...");

        // Initialize TestNG
        TestNG testng = new TestNG();

        // Define which test classes to run
        testng.setTestClasses(new Class[] {
                DriverRegistrationTest.class
                // You can add other test classes here, e.g., UserRegistrationTest.class
        });

        // Run the tests
        testng.run();

        System.out.println("Tests execution completed.");
    }
}
