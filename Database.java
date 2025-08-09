package com;
import java.sql.Connection;
import java.sql.DriverManager;

public class Database {
    public static Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/library", "root", "Anya@123");
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
