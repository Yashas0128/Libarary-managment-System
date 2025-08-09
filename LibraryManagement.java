package com;

import java.sql.*;
import java.util.Scanner;

public class LibraryManagement {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. Add Book\n2. Issue Book\n3. Return Book\n4. View Issued Books\n5. Exit");
            int choice = sc.nextInt();
            switch (choice) {
                case 1: addBook(); break;
                case 2: issueBook(); break;
                case 3: returnBook(); break;
                case 4: viewIssuedBooks(); break;
                case 5: System.exit(0);
            }
        }
    }

    static void addBook() {
        try (Connection con = Database.connect()) {
            System.out.print("Book Name: ");
            String name = sc.next();
            System.out.print("Author: ");
            String author = sc.next();
            System.out.print("Genre: ");
            String genre = sc.next();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO books (book_name, author, genre) VALUES (?, ?, ?)"
            );
            ps.setString(1, name);
            ps.setString(2, author);
            ps.setString(3, genre);
            ps.executeUpdate();
            System.out.println("Book added!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    static void issueBook() {
        try (Connection con = Database.connect()) {
            System.out.print("User ID: ");
            int uid = sc.nextInt();
            System.out.print("Book ID: ");
            int bid = sc.nextInt();
            System.out.print("Due date (YYYY-MM-DD): ");
            String due = sc.next();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO issued_books (uid, bid, issued_date, due_date) VALUES (?, ?, CURDATE(), ?)"
            );
            ps.setInt(1, uid);
            ps.setInt(2, bid);
            ps.setString(3, due);
            ps.executeUpdate();
            // Update book availability
            PreparedStatement ps2 = con.prepareStatement(
                "UPDATE books SET available = 0 WHERE bid = ?"
            );
            ps2.setInt(1, bid);
            ps2.executeUpdate();
            System.out.println("Book issued!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    static void returnBook() {
        try (Connection con = Database.connect()) {
            System.out.print("Issued Book ID: ");
            int iid = sc.nextInt();
            // Mark as returned
            PreparedStatement ps = con.prepareStatement(
                "UPDATE issued_books SET returned = TRUE WHERE iid = ?"
            );
            ps.setInt(1, iid);
            ps.executeUpdate();
            // Make book available again
            PreparedStatement ps2 = con.prepareStatement(
                "UPDATE books SET available = 1 WHERE bid = (SELECT bid FROM issued_books WHERE iid = ?)"
            );
            ps2.setInt(1, iid);
            ps2.executeUpdate();
            System.out.println("Book returned!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    static void viewIssuedBooks() {
        try (Connection con = Database.connect()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT * FROM issued_books WHERE returned = FALSE"
            );
            System.out.println("Issued Books:");
            while (rs.next()) {
                System.out.println("IID: " + rs.getInt("iid") +
                                   ", User ID: " + rs.getInt("uid") +
                                   ", Book ID: " + rs.getInt("bid") +
                                   ", Due: " + rs.getString("due_date"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
