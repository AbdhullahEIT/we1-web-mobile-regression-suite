package org.we1Customer.AutomationFrameWork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String URL = "jdbc:postgresql://194.233.75.197:5432/we1";
    private static final String USER = "postgres";
    private static final String PASSWORD = "we12025";

    /**
     * Connects to the DB and fetches the latest OTP generated for a ride booking.
     * Retries for up to 30 seconds if the OTP isn't available yet.
     */
    public static String getLatestRideOtp() {
        System.out.println("[DB] Attempting to fetch the latest ride OTP...");
        int maxRetries = 15;
        int delayMs = 2000;

        for (int i = 0; i < maxRetries; i++) {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
                Statement stmt = conn.createStatement();
                // We order by id DESC as it's typically an auto-incrementing primary key for the newest ride.
                // We also filter where status = 1 (active) maybe, or simply get the latest ride's OTP.
                ResultSet rs = stmt.executeQuery("SELECT otp FROM we1.user_ride_booking ORDER BY id DESC LIMIT 1");
                
                if (rs.next()) {
                    String otp = rs.getString("otp");
                    if (otp != null && !otp.trim().isEmpty()) {
                        System.out.println("[DB] Successfully retrieved OTP: " + otp);
                        return otp;
                    }
                }
            } catch (Exception e) {
                System.out.println("[DB] Error fetching OTP: " + e.getMessage());
            }

            try {
                System.out.println("[DB] OTP not yet populated. Retrying in " + (delayMs / 1000) + " seconds...");
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[DB] Failed to retrieve OTP within the timeout period.");
        return null;
    }
}
