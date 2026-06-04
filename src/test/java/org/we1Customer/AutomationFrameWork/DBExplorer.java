package org.we1Customer.AutomationFrameWork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBExplorer {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://194.233.75.197:5432/we1";
        String user = "postgres";
        String password = "we12025";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT column_name FROM information_schema.columns WHERE table_name='user_ride_booking'");
            while(rs.next()) {
                System.out.println(rs.getString("column_name"));
            }
            
            System.out.println("\nLatest 1 row:");
            ResultSet rs2 = stmt.executeQuery("SELECT * FROM we1.user_ride_booking ORDER BY id DESC LIMIT 1"); // Assuming 'id' exists
            int columnCount = rs2.getMetaData().getColumnCount();
            if(rs2.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.println(rs2.getMetaData().getColumnName(i) + ": " + rs2.getString(i));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
