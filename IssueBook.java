package com;
import java.sql.*;
import java.util.Scanner;

public class IssueBook {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter User ID: ");
        int uid = sc.nextInt();

        System.out.print("Enter Book ID: ");
        int bid = sc.nextInt();

        System.out.print("Enter due date (YYYY-MM-DD): ");
        String dueDate = sc.next();

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/library", "root", "yourpassword")) {
            // Check if book is available
            PreparedStatement checkBook = con.prepareStatement(
                "SELECT available FROM books WHERE bid = ?");
            checkBook.setInt(1, bid);
            ResultSet rs = checkBook.executeQuery();
            if (rs.next() && rs.getInt("available") == 1) {
                // Issue the book
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO issued_books (uid, bid, issued_date, due_date) VALUES (?, ?, CURDATE(), ?)");
                ps.setInt(1, uid);
                ps.setInt(2, bid);
                ps.setString(3, dueDate);
                ps.executeUpdate();

                // Update book availability
                PreparedStatement updateBook = con.prepareStatement(
                    "UPDATE books SET available = 0 WHERE bid = ?");
                updateBook.setInt(1, bid);
                updateBook.executeUpdate();

                System.out.println("Book issued successfully!");
            } else {
                System.out.println("Book is not available.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
