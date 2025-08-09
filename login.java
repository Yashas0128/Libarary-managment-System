package com;
import java.util.Scanner;
import java.sql.*;
public class login {
	public static String loginUser() {
	    Scanner sc = new Scanner(System.in);
	    System.out.print("Username: ");
	    String username = sc.nextLine();
	    System.out.print("Password: ");
	    String password = sc.nextLine();

	    try (Connection con = Database.connect()) {
	        PreparedStatement ps = con.prepareStatement(
	            "SELECT user_type FROM users WHERE username=? AND password=?"
	        );
	        ps.setString(1, username);
	        ps.setString(2, password);
	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            String userType = rs.getString("user_type");
	            System.out.println("Login successful as " + userType + "!");
	            return userType;
	        } else {
	            System.out.println("Login failed. Incorrect username or password.");
	            return null;
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    }
	}


}
