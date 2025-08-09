package com;

import static spark.Spark.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibraryWeb {
    public static void main(String[] args) {
        // Show all books
        get("/books", (req, res) -> {
            List<Book> books = new ArrayList<>();
            try (Connection con = Database.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM books")) {
                while (rs.next()) {
                    Book b = new Book();
                    b.bid = rs.getInt("bid");
                    b.bookName = rs.getString("book_name");
                    b.author = rs.getString("author");
                    b.genre = rs.getString("genre");
                    b.available = rs.getInt("available");
                    books.add(b);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            StringBuilder html = new StringBuilder("<h2>All Books</h2><table border='1'><tr><th>ID</th><th>Name</th><th>Author</th><th>Genre</th><th>Status</th></tr>");
            for (Book b : books) {
                html.append("<tr>")
                    .append("<td>").append(b.bid).append("</td>")
                    .append("<td>").append(b.bookName).append("</td>")
                    .append("<td>").append(b.author).append("</td>")
                    .append("<td>").append(b.genre).append("</td>")
                    .append("<td>").append(b.available == 1 ? "Available" : "Issued").append("</td>")
                    .append("</tr>");
            }
            html.append("</table>");
            html.append("<br><a href='/issued'>View Issued Books</a>");
            return html.toString();
        });

        // Show issued books
        get("/issued", (req, res) -> {
            StringBuilder html = new StringBuilder("<h2>Issued Books</h2><table border='1'><tr><th>IID</th><th>User ID</th><th>Book ID</th><th>Issued Date</th><th>Due Date</th></tr>");
            try (Connection con = Database.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM issued_books WHERE returned = FALSE")) {
                while (rs.next()) {
                    html.append("<tr>")
                        .append("<td>").append(rs.getInt("iid")).append("</td>")
                        .append("<td>").append(rs.getInt("uid")).append("</td>")
                        .append("<td>").append(rs.getInt("bid")).append("</td>")
                        .append("<td>").append(rs.getString("issued_date")).append("</td>")
                        .append("<td>").append(rs.getString("due_date")).append("</td>")
                        .append("</tr>");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            html.append("</table>");
            html.append("<br><a href='/books'>Back to All Books</a>");
            return html.toString();
        });
    }
}
